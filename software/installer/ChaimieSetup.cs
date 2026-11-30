using System;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Threading;
using System.Windows.Forms;
using ChaimieSetupUi;

namespace ChaimieInstaller
{
    internal static class Program
    {
        [STAThread]
        private static void Main(string[] args)
        {
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);

            bool silent = HasFlag(args, "/S") || HasFlag(args, "/SILENT");
            string target = FindArgument(args, "/D=");
            if (string.IsNullOrEmpty(target))
            {
                string existing = AppRegistry.ReadInstallLocation();
                target = string.IsNullOrEmpty(existing) ? AppPaths.DefaultInstallDir() : existing;
            }

            if (silent)
            {
                try
                {
                    SetupEngine.Install(target, false, false, null);
                }
                catch (Exception ex)
                {
                    MessageBox.Show(ex.Message, "Chaimie Launcher", MessageBoxButtons.OK, MessageBoxIcon.Error);
                    Environment.Exit(1);
                }
                return;
            }

            Application.Run(new SetupForm(target));
        }

        private static bool HasFlag(string[] args, string flag)
        {
            foreach (string arg in args)
            {
                if (string.Equals(arg, flag, StringComparison.OrdinalIgnoreCase)) return true;
            }
            return false;
        }

        private static string FindArgument(string[] args, string prefix)
        {
            foreach (string arg in args)
            {
                if (arg.StartsWith(prefix, StringComparison.OrdinalIgnoreCase))
                {
                    return arg.Substring(prefix.Length).Trim().Trim('"');
                }
            }
            return null;
        }
    }

    internal static class SetupEngine
    {
        public static void Install(string targetDir, bool desktopShortcut, bool launchAfter,
            Action<int, string> progress)
        {
            if (string.IsNullOrEmpty(targetDir))
            {
                throw new InvalidOperationException("请选择安装目录。");
            }

            string dir = Path.GetFullPath(targetDir);
            string rootPath = Path.GetPathRoot(dir);
            if (!string.IsNullOrEmpty(rootPath)
                && string.Equals(dir.TrimEnd(Path.DirectorySeparatorChar),
                    rootPath.TrimEnd(Path.DirectorySeparatorChar), StringComparison.OrdinalIgnoreCase))
            {
                throw new InvalidOperationException("请不要把启动器直接安装到磁盘根目录。");
            }
            Directory.CreateDirectory(dir);
            ExtractPayload(dir, progress);
            File.WriteAllText(Path.Combine(dir, ".chaimie-install"),
                "Chaimie Launcher " + ChaimieLauncher.BuildInfo.Version);

            string exe = Path.Combine(dir, "ChaimieLauncher.exe");
            string icon = Path.Combine(dir, "icon.ico");
            Shortcuts.Create(AppPaths.StartMenuShortcut(), exe, dir, icon);
            if (desktopShortcut)
            {
                Shortcuts.Create(AppPaths.DesktopShortcut(), exe, dir, icon);
            }
            AppRegistry.Write(dir, ChaimieLauncher.BuildInfo.Version);

            if (progress != null) progress(100, "安装完成");
            if (launchAfter) StartApp(exe);
        }

        public static void ExtractPayload(string dir, Action<int, string> progress)
        {
            using (Stream stream = Assembly.GetExecutingAssembly().GetManifestResourceStream("payload.zip"))
            {
                if (stream == null)
                {
                    throw new InvalidOperationException("安装包数据缺失，请重新下载。");
                }
                using (ZipArchive archive = new ZipArchive(stream, ZipArchiveMode.Read))
                {
                    int total = Math.Max(1, archive.Entries.Count);
                    int index = 0;
                    string root = Path.GetFullPath(dir).TrimEnd(Path.DirectorySeparatorChar)
                        + Path.DirectorySeparatorChar;
                    foreach (ZipArchiveEntry entry in archive.Entries)
                    {
                        index++;
                        if (string.IsNullOrEmpty(entry.Name)) continue;
                        string destination = Path.GetFullPath(Path.Combine(dir, entry.FullName));
                        if (!destination.StartsWith(root, StringComparison.OrdinalIgnoreCase))
                        {
                            throw new InvalidDataException("安装包包含非法路径。");
                        }
                        string folder = Path.GetDirectoryName(destination);
                        if (!string.IsNullOrEmpty(folder)) Directory.CreateDirectory(folder);
                        if (File.Exists(destination))
                        {
                            File.SetAttributes(destination, FileAttributes.Normal);
                        }
                        entry.ExtractToFile(destination, true);
                        if (progress != null)
                        {
                            progress(index * 100 / total, "正在安装 " + entry.FullName);
                        }
                    }
                }
            }
        }

        public static void StartApp(string exe)
        {
            try
            {
                Process.Start(new ProcessStartInfo(exe)
                {
                    WorkingDirectory = Path.GetDirectoryName(exe),
                    UseShellExecute = true
                });
            }
            catch (Exception)
            {
            }
        }
    }

    internal sealed class SetupForm : DarkForm
    {
        private readonly Panel body;
        private readonly Panel welcome;
        private readonly Panel progressPage;
        private readonly Panel finishPage;
        private readonly TextBox dirBox;
        private readonly CheckBox desktopBox;
        private readonly CheckBox launchBox;
        private readonly Label error;
        private readonly AccentProgress bar;
        private readonly Label status;
        private readonly Label finishPath;
        private readonly CheckBox finishLaunch;
        private bool installing;
        private bool desktopChoice;
        private bool launchChoice;

        public SetupForm(string target)
        {
            Text = "Chaimie Launcher Setup";
            ClientSize = new Size(640, 480);
            InitChrome("柴米启动器 · 安装程序");

            body = new Panel();
            body.SetBounds(0, 48, ClientSize.Width, ClientSize.Height - 48);
            body.BackColor = Palette.Bg;
            Controls.Add(body);

            welcome = new Panel();
            welcome.Dock = DockStyle.Fill;
            welcome.BackColor = Palette.Bg;

            Label heading = Ui.Label("安装柴米启动器", Palette.Heading, Palette.Text);
            heading.Location = new Point(28, 14);
            welcome.Controls.Add(heading);

            Label sub = Ui.Label("版本 v" + ChaimieLauncher.BuildInfo.Version
                + " · 安装包不内置 Java，缺少时启动器会在同意隐私政策后自动下载", Palette.Small, Palette.Muted);
            sub.Location = new Point(30, 60);
            welcome.Controls.Add(sub);

            Label dirLabel = Ui.Label("安装目录", Palette.Body, Palette.TextSoft);
            dirLabel.Location = new Point(30, 104);
            welcome.Controls.Add(dirLabel);

            dirBox = Ui.Input();
            dirBox.SetBounds(30, 128, 452, 30);
            dirBox.Text = target;
            welcome.Controls.Add(dirBox);

            Button browse = Ui.Ghost("浏览…");
            browse.SetBounds(492, 126, 110, 32);
            browse.Click += delegate { BrowseFolder(); };
            welcome.Controls.Add(browse);

            desktopBox = Ui.Check("创建桌面快捷方式", true);
            desktopBox.Location = new Point(30, 178);
            welcome.Controls.Add(desktopBox);

            launchBox = Ui.Check("安装完成后启动柴米启动器", true);
            launchBox.Location = new Point(30, 206);
            welcome.Controls.Add(launchBox);

            error = Ui.Label(string.Empty, Palette.Small, Palette.Danger);
            error.AutoSize = false;
            error.SetBounds(30, 240, 580, 20);
            welcome.Controls.Add(error);

            Label hint = Ui.Label("安装位置写入当前用户，不需要管理员权限；可随时从 Windows 应用列表卸载。",
                Palette.Small, Palette.Muted);
            hint.Location = new Point(30, 292);
            welcome.Controls.Add(hint);

            Button install = Ui.Primary("安装");
            install.SetBounds(392, 372, 132, 38);
            install.Click += delegate { StartInstall(); };
            welcome.Controls.Add(install);

            Button cancel = Ui.Ghost("取消");
            cancel.SetBounds(534, 372, 78, 38);
            cancel.Click += delegate { Close(); };
            welcome.Controls.Add(cancel);

            progressPage = new Panel();
            progressPage.Dock = DockStyle.Fill;
            progressPage.BackColor = Palette.Bg;
            progressPage.Visible = false;

            Label progressHeading = Ui.Label("正在安装", Palette.Heading, Palette.Text);
            progressHeading.Location = new Point(30, 66);
            progressPage.Controls.Add(progressHeading);

            Label progressSub = Ui.Label("请稍候，正在复制文件并创建快捷方式。", Palette.Body, Palette.TextSoft);
            progressSub.Location = new Point(32, 112);
            progressPage.Controls.Add(progressSub);

            bar = new AccentProgress();
            bar.SetBounds(30, 170, 580, 10);
            progressPage.Controls.Add(bar);

            status = Ui.Label("正在准备安装…", Palette.Body, Palette.Text);
            status.AutoSize = false;
            status.SetBounds(30, 196, 580, 22);
            progressPage.Controls.Add(status);

            Label progressHint = Ui.Label("安装期间请不要关闭窗口。", Palette.Small, Palette.Muted);
            progressHint.Location = new Point(30, 300);
            progressPage.Controls.Add(progressHint);

            finishPage = new Panel();
            finishPage.Dock = DockStyle.Fill;
            finishPage.BackColor = Palette.Bg;
            finishPage.Visible = false;

            Label done = Ui.Label("安装完成", Palette.Heading, Palette.AccentSoft);
            done.Location = new Point(30, 66);
            finishPage.Controls.Add(done);

            Label doneSub = Ui.Label("柴米启动器已安装到：", Palette.Body, Palette.TextSoft);
            doneSub.Location = new Point(30, 118);
            finishPage.Controls.Add(doneSub);

            finishPath = Ui.Label(string.Empty, Palette.Body, Palette.Text);
            finishPath.AutoSize = false;
            finishPath.SetBounds(30, 146, 580, 22);
            finishPage.Controls.Add(finishPath);

            finishLaunch = Ui.Check("运行柴米启动器", true);
            finishLaunch.Location = new Point(30, 196);
            finishPage.Controls.Add(finishLaunch);

            Button finish = Ui.Primary("完成");
            finish.SetBounds(392, 372, 132, 38);
            finish.Click += delegate { FinishInstall(); };
            finishPage.Controls.Add(finish);

            Button openDir = Ui.Ghost("打开安装目录");
            openDir.SetBounds(260, 372, 118, 38);
            openDir.Click += delegate { OpenFolder(finishPath.Text); };
            finishPage.Controls.Add(openDir);

            body.Controls.Add(welcome);
            body.Controls.Add(progressPage);
            body.Controls.Add(finishPage);
            ShowPage(welcome);
        }

        private void BrowseFolder()
        {
            using (FolderBrowserDialog dialog = new FolderBrowserDialog())
            {
                dialog.Description = "选择柴米启动器的安装目录";
                dialog.ShowNewFolderButton = true;
                try
                {
                    if (Directory.Exists(dirBox.Text)) dialog.SelectedPath = dirBox.Text;
                }
                catch (Exception)
                {
                }
                if (dialog.ShowDialog(this) == DialogResult.OK)
                {
                    dirBox.Text = dialog.SelectedPath;
                    error.Text = string.Empty;
                }
            }
        }

        private void StartInstall()
        {
            string target = dirBox.Text.Trim();
            if (target.Length == 0)
            {
                error.Text = "请选择安装目录。";
                return;
            }
            try
            {
                Path.GetFullPath(target);
            }
            catch (Exception)
            {
                error.Text = "安装目录无效。";
                return;
            }

            desktopChoice = desktopBox.Checked;
            launchChoice = launchBox.Checked;
            installing = true;
            CloseButton.Enabled = false;
            bar.Value = 0;
            status.Text = "正在准备安装…";
            ShowPage(progressPage);

            ThreadPool.QueueUserWorkItem(delegate
            {
                try
                {
                    SetupEngine.Install(target, desktopChoice, false, delegate(int percent, string text)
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
                        installing = false;
                        CloseButton.Enabled = true;
                        finishPath.Text = Path.GetFullPath(target);
                        finishLaunch.Checked = launchChoice;
                        ShowPage(finishPage);
                    });
                }
                catch (Exception ex)
                {
                    BeginInvoke((MethodInvoker)delegate
                    {
                        installing = false;
                        CloseButton.Enabled = true;
                        ShowPage(welcome);
                        error.Text = "安装失败：" + ex.Message;
                    });
                }
            });
        }

        private void FinishInstall()
        {
            if (finishLaunch.Checked)
            {
                SetupEngine.StartApp(Path.Combine(finishPath.Text, "ChaimieLauncher.exe"));
            }
            Close();
        }

        private void ShowPage(Panel page)
        {
            welcome.Visible = page == welcome;
            progressPage.Visible = page == progressPage;
            finishPage.Visible = page == finishPage;
            page.BringToFront();
        }

        private static void OpenFolder(string path)
        {
            try
            {
                Process.Start(new ProcessStartInfo(path) { UseShellExecute = true });
            }
            catch (Exception)
            {
            }
        }

        protected override void OnCloseRequested()
        {
            if (installing) return;
            Close();
        }

        protected override void OnFormClosing(FormClosingEventArgs e)
        {
            if (installing)
            {
                e.Cancel = true;
                return;
            }
            base.OnFormClosing(e);
        }
    }
}
