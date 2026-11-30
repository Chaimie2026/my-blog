using System;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.Threading;
using System.Windows.Forms;
using ChaimieSetupUi;

namespace ChaimieUninstaller
{
    internal static class Program
    {
        [STAThread]
        private static void Main(string[] args)
        {
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);

            bool silent = false;
            foreach (string arg in args)
            {
                if (string.Equals(arg, "/S", StringComparison.OrdinalIgnoreCase)
                    || string.Equals(arg, "/SILENT", StringComparison.OrdinalIgnoreCase))
                {
                    silent = true;
                }
            }

            string dir = AppDomain.CurrentDomain.BaseDirectory.TrimEnd(Path.DirectorySeparatorChar);
            if (silent)
            {
                try
                {
                    UninstallEngine.Run(dir, null);
                }
                catch (Exception)
                {
                    Environment.Exit(1);
                }
                return;
            }

            Application.Run(new UninstallForm(dir));
        }
    }

    internal static class UninstallEngine
    {
        public static void Run(string dir, Action<int, string> progress)
        {
            Step(progress, 8, "正在删除快捷方式…");
            Shortcuts.Delete(AppPaths.StartMenuShortcut());
            Shortcuts.Delete(AppPaths.DesktopShortcut());

            Step(progress, 30, "正在清理注册表…");
            AppRegistry.Remove();

            Step(progress, 55, "正在删除程序文件…");
            bool managed = File.Exists(Path.Combine(dir, ".chaimie-install"))
                || File.Exists(Path.Combine(dir, "ChaimieLauncher.exe"));
            if (managed)
            {
                DeleteContents(dir);
                Step(progress, 85, "正在完成卸载…");
                ScheduleDirectoryRemoval(dir);
            }
            else
            {
                Step(progress, 85, "已清理快捷方式与注册表，程序目录未动。");
            }

            Step(progress, 100, "卸载完成");
        }

        private static void DeleteContents(string dir)
        {
            if (!Directory.Exists(dir)) return;
            string self = Path.GetFullPath(Application.ExecutablePath);
            foreach (string file in Directory.GetFiles(dir, "*", SearchOption.AllDirectories))
            {
                if (string.Equals(Path.GetFullPath(file), self, StringComparison.OrdinalIgnoreCase)) continue;
                try
                {
                    File.SetAttributes(file, FileAttributes.Normal);
                    File.Delete(file);
                }
                catch (Exception)
                {
                }
            }
            foreach (string folder in Directory.GetDirectories(dir))
            {
                try
                {
                    Directory.Delete(folder, true);
                }
                catch (Exception)
                {
                }
            }
        }

        private static void ScheduleDirectoryRemoval(string dir)
        {
            try
            {
                ProcessStartInfo info = new ProcessStartInfo("cmd.exe",
                    "/c ping 127.0.0.1 -n 4 >nul & rmdir /s /q \"" + dir + "\"");
                info.CreateNoWindow = true;
                info.UseShellExecute = false;
                info.WindowStyle = ProcessWindowStyle.Hidden;
                Process.Start(info);
            }
            catch (Exception)
            {
            }
        }

        private static void Step(Action<int, string> progress, int value, string text)
        {
            if (progress != null) progress(value, text);
        }
    }

    internal sealed class UninstallForm : DarkForm
    {
        private readonly string installDir;
        private readonly Panel body;
        private readonly Panel confirmPage;
        private readonly Panel progressPage;
        private readonly Panel finishPage;
        private readonly CheckBox confirmBox;
        private readonly Label error;
        private readonly AccentProgress bar;
        private readonly Label status;
        private bool working;

        public UninstallForm(string installDir)
        {
            this.installDir = installDir;
            Text = "Chaimie Launcher Uninstall";
            ClientSize = new Size(620, 420);
            InitChrome("柴米启动器 · 卸载程序");

            body = new Panel();
            body.SetBounds(0, 48, ClientSize.Width, ClientSize.Height - 48);
            body.BackColor = Palette.Bg;
            Controls.Add(body);

            confirmPage = new Panel();
            confirmPage.Dock = DockStyle.Fill;
            confirmPage.BackColor = Palette.Bg;

            Label heading = Ui.Label("卸载柴米启动器", Palette.Heading, Palette.Text);
            heading.Location = new Point(28, 14);
            confirmPage.Controls.Add(heading);

            Label sub = Ui.Label("将删除程序文件、开始菜单和桌面快捷方式，以及注册表中的卸载项：",
                Palette.Body, Palette.TextSoft);
            sub.Location = new Point(30, 62);
            confirmPage.Controls.Add(sub);

            Label path = Ui.Label(installDir, Palette.Body, Palette.Text);
            path.AutoSize = false;
            path.SetBounds(30, 92, 560, 22);
            confirmPage.Controls.Add(path);

            Label keep = Ui.Label("用户设置（~/.chaimie-desktop，包含隐私同意状态和界面语言）不会自动删除。",
                Palette.Small, Palette.Muted);
            keep.Location = new Point(30, 130);
            confirmPage.Controls.Add(keep);

            confirmBox = Ui.Check("我确认卸载柴米启动器", false);
            confirmBox.Location = new Point(30, 176);
            confirmPage.Controls.Add(confirmBox);

            error = Ui.Label(string.Empty, Palette.Small, Palette.Danger);
            error.AutoSize = false;
            error.SetBounds(30, 210, 560, 20);
            confirmPage.Controls.Add(error);

            Label hint = Ui.Label("卸载完成后，可以随时从软件页重新安装。", Palette.Small, Palette.Muted);
            hint.Location = new Point(30, 252);
            confirmPage.Controls.Add(hint);

            Button uninstall = Ui.Danger("卸载");
            uninstall.SetBounds(372, 330, 132, 38);
            uninstall.Click += delegate { StartUninstall(); };
            confirmPage.Controls.Add(uninstall);

            Button cancel = Ui.Ghost("取消");
            cancel.SetBounds(514, 330, 78, 38);
            cancel.Click += delegate { Close(); };
            confirmPage.Controls.Add(cancel);

            progressPage = new Panel();
            progressPage.Dock = DockStyle.Fill;
            progressPage.BackColor = Palette.Bg;
            progressPage.Visible = false;

            Label progressHeading = Ui.Label("正在卸载", Palette.Heading, Palette.Text);
            progressHeading.Location = new Point(30, 66);
            progressPage.Controls.Add(progressHeading);

            Label progressSub = Ui.Label("请稍候，正在清理快捷方式、注册表和程序文件。", Palette.Body, Palette.TextSoft);
            progressSub.Location = new Point(32, 112);
            progressPage.Controls.Add(progressSub);

            bar = new AccentProgress();
            bar.SetBounds(30, 160, 560, 10);
            progressPage.Controls.Add(bar);

            status = Ui.Label("正在准备卸载…", Palette.Body, Palette.Text);
            status.AutoSize = false;
            status.SetBounds(30, 186, 560, 22);
            progressPage.Controls.Add(status);

            finishPage = new Panel();
            finishPage.Dock = DockStyle.Fill;
            finishPage.BackColor = Palette.Bg;
            finishPage.Visible = false;

            Label done = Ui.Label("卸载完成", Palette.Heading, Palette.AccentSoft);
            done.Location = new Point(30, 66);
            finishPage.Controls.Add(done);

            Label doneSub = Ui.Label("柴米启动器已从这台电脑卸载。", Palette.Body, Palette.TextSoft);
            doneSub.Location = new Point(30, 118);
            finishPage.Controls.Add(doneSub);

            Button close = Ui.Primary("完成");
            close.SetBounds(372, 330, 132, 38);
            close.Click += delegate { Close(); };
            finishPage.Controls.Add(close);

            body.Controls.Add(confirmPage);
            body.Controls.Add(progressPage);
            body.Controls.Add(finishPage);
            ShowPage(confirmPage);
        }

        private void StartUninstall()
        {
            if (!confirmBox.Checked)
            {
                error.Text = "请先勾选确认项。";
                return;
            }

            working = true;
            CloseButton.Enabled = false;
            error.Text = string.Empty;
            bar.Value = 0;
            status.Text = "正在准备卸载…";
            ShowPage(progressPage);

            ThreadPool.QueueUserWorkItem(delegate
            {
                try
                {
                    UninstallEngine.Run(installDir, delegate(int percent, string text)
                    {
                        try
                        {
                            BeginInvoke((MethodInvoker)delegate
                            {
                                bar.Value = percent;
                                status.Text = text;
                            });
                        }
                        catch (Exception)
                        {
                        }
                    });
                    BeginInvoke((MethodInvoker)delegate
                    {
                        working = false;
                        CloseButton.Enabled = true;
                        ShowPage(finishPage);
                    });
                }
                catch (Exception ex)
                {
                    BeginInvoke((MethodInvoker)delegate
                    {
                        working = false;
                        CloseButton.Enabled = true;
                        ShowPage(confirmPage);
                        error.Text = "卸载失败：" + ex.Message;
                    });
                }
            });
        }

        private void ShowPage(Panel page)
        {
            confirmPage.Visible = page == confirmPage;
            progressPage.Visible = page == progressPage;
            finishPage.Visible = page == finishPage;
            page.BringToFront();
        }

        protected override void OnCloseRequested()
        {
            if (working) return;
            Close();
        }

        protected override void OnFormClosing(FormClosingEventArgs e)
        {
            if (working)
            {
                e.Cancel = true;
                return;
            }
            base.OnFormClosing(e);
        }
    }
}
