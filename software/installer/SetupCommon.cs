using System;
using System.Drawing;
using System.IO;
using System.Windows.Forms;
using Microsoft.Win32;

namespace ChaimieSetupUi
{
    internal static class Palette
    {
        public static readonly Color Bg = Color.FromArgb(0x12, 0x15, 0x1C);
        public static readonly Color BgElev = Color.FromArgb(0x1B, 0x20, 0x29);
        public static readonly Color Line = Color.FromArgb(0x2A, 0x31, 0x40);
        public static readonly Color Text = Color.FromArgb(0xE8, 0xEC, 0xF3);
        public static readonly Color TextSoft = Color.FromArgb(0xB9, 0xC1, 0xD0);
        public static readonly Color Muted = Color.FromArgb(0x8B, 0x94, 0xA7);
        public static readonly Color Accent = Color.FromArgb(0x2E, 0xE6, 0xC5);
        public static readonly Color AccentSoft = Color.FromArgb(0x63, 0xF2, 0xD8);
        public static readonly Color Danger = Color.FromArgb(0xFF, 0x6B, 0x6B);
        public static readonly Color Ink = Color.FromArgb(0x0B, 0x0F, 0x14);

        public static readonly Font Body = new Font("Microsoft YaHei UI", 9.5f);
        public static readonly Font Small = new Font("Microsoft YaHei UI", 8.5f);
        public static readonly Font Heading = new Font("Microsoft YaHei UI", 17f, FontStyle.Bold);
        public static readonly Font Section = new Font("Microsoft YaHei UI", 12f, FontStyle.Bold);
    }

    internal static class Ui
    {
        public static Label Label(string text, Font font, Color color)
        {
            Label label = new Label();
            label.Text = text;
            label.Font = font;
            label.ForeColor = color;
            label.BackColor = Color.Transparent;
            label.AutoSize = true;
            return label;
        }

        public static Button Primary(string text)
        {
            Button button = BaseButton(text);
            button.BackColor = Palette.Accent;
            button.ForeColor = Palette.Ink;
            button.Font = new Font("Microsoft YaHei UI", 9.5f, FontStyle.Bold);
            return button;
        }

        public static Button Danger(string text)
        {
            Button button = BaseButton(text);
            button.BackColor = Palette.Danger;
            button.ForeColor = Palette.Ink;
            button.Font = new Font("Microsoft YaHei UI", 9.5f, FontStyle.Bold);
            return button;
        }

        public static Button Ghost(string text)
        {
            Button button = BaseButton(text);
            button.BackColor = Palette.BgElev;
            button.ForeColor = Palette.TextSoft;
            return button;
        }

        private static Button BaseButton(string text)
        {
            Button button = new Button();
            button.Text = text;
            button.FlatStyle = FlatStyle.Flat;
            button.FlatAppearance.BorderSize = 0;
            button.FlatAppearance.MouseOverBackColor = Palette.Line;
            button.UseVisualStyleBackColor = false;
            button.Cursor = Cursors.Hand;
            button.Font = Palette.Body;
            button.Size = new Size(118, 36);
            return button;
        }

        public static TextBox Input()
        {
            TextBox box = new TextBox();
            box.BackColor = Palette.BgElev;
            box.ForeColor = Palette.Text;
            box.BorderStyle = BorderStyle.FixedSingle;
            box.Font = Palette.Body;
            return box;
        }

        public static CheckBox Check(string text, bool isChecked)
        {
            CheckBox box = new CheckBox();
            box.Text = text;
            box.Checked = isChecked;
            box.ForeColor = Palette.TextSoft;
            box.BackColor = Palette.Bg;
            box.FlatStyle = FlatStyle.Flat;
            box.Font = Palette.Body;
            box.AutoSize = true;
            return box;
        }
    }

    internal class AccentProgress : Control
    {
        private int current;

        public int Value
        {
            get { return current; }
            set
            {
                current = Math.Max(0, Math.Min(100, value));
                Invalidate();
            }
        }

        public AccentProgress()
        {
            DoubleBuffered = true;
            Height = 10;
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            using (SolidBrush back = new SolidBrush(Palette.BgElev))
            {
                e.Graphics.FillRectangle(back, ClientRectangle);
            }
            int width = (int)(ClientSize.Width * current / 100.0);
            if (width > 0)
            {
                using (SolidBrush fill = new SolidBrush(Palette.Accent))
                {
                    e.Graphics.FillRectangle(fill, 0, 0, width, ClientSize.Height);
                }
            }
        }
    }

    internal class DarkForm : Form
    {
        private bool dragging;
        private Point dragStart;
        protected Button CloseButton;

        public DarkForm()
        {
            FormBorderStyle = FormBorderStyle.None;
            StartPosition = FormStartPosition.CenterScreen;
            BackColor = Palette.Bg;
            ForeColor = Palette.TextSoft;
            Font = Palette.Body;
            DoubleBuffered = true;
            try
            {
                Icon = Icon.ExtractAssociatedIcon(Application.ExecutablePath);
            }
            catch (Exception)
            {
            }
        }

        protected void InitChrome(string title)
        {
            Panel bar = new Panel();
            bar.SetBounds(0, 0, ClientSize.Width, 48);
            bar.BackColor = Palette.Bg;

            Label titleLabel = new Label();
            titleLabel.Text = title;
            titleLabel.Font = new Font("Microsoft YaHei UI", 10f);
            titleLabel.ForeColor = Palette.Muted;
            titleLabel.BackColor = Color.Transparent;
            titleLabel.AutoSize = false;
            titleLabel.SetBounds(20, 14, ClientSize.Width - 80, 22);
            titleLabel.MouseDown += DragStart;
            titleLabel.MouseMove += DragMove;
            titleLabel.MouseUp += DragEnd;
            bar.MouseDown += DragStart;
            bar.MouseMove += DragMove;
            bar.MouseUp += DragEnd;

            CloseButton = new Button();
            CloseButton.Text = "✕";
            CloseButton.Font = new Font("Segoe UI", 10f);
            CloseButton.ForeColor = Palette.Muted;
            CloseButton.BackColor = Palette.Bg;
            CloseButton.FlatStyle = FlatStyle.Flat;
            CloseButton.FlatAppearance.BorderSize = 0;
            CloseButton.FlatAppearance.MouseOverBackColor = Palette.Line;
            CloseButton.SetBounds(ClientSize.Width - 46, 0, 46, 46);
            CloseButton.Cursor = Cursors.Hand;
            CloseButton.Click += delegate { OnCloseRequested(); };

            bar.Controls.Add(titleLabel);
            bar.Controls.Add(CloseButton);
            Controls.Add(bar);
            titleLabel.BringToFront();
            CloseButton.BringToFront();
        }

        protected virtual void OnCloseRequested()
        {
            Close();
        }

        private void DragStart(object sender, MouseEventArgs e)
        {
            if (e.Button != MouseButtons.Left) return;
            dragging = true;
            dragStart = e.Location;
        }

        private void DragMove(object sender, MouseEventArgs e)
        {
            if (!dragging) return;
            Point screen = ((Control)sender).PointToScreen(e.Location);
            Location = new Point(screen.X - dragStart.X, screen.Y - dragStart.Y);
        }

        private void DragEnd(object sender, MouseEventArgs e)
        {
            dragging = false;
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            base.OnPaint(e);
            using (Pen pen = new Pen(Palette.Line))
            {
                e.Graphics.DrawRectangle(pen, 0, 0, Width - 1, Height - 1);
            }
        }
    }

    internal static class AppPaths
    {
        public static string DefaultInstallDir()
        {
            return Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                "Programs", "ChaimieLauncher");
        }

        public static string StartMenuShortcut()
        {
            return Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.StartMenu),
                "Programs", "Chaimie Launcher.lnk");
        }

        public static string DesktopShortcut()
        {
            return Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory),
                "Chaimie Launcher.lnk");
        }
    }

    internal static class Shortcuts
    {
        public static void Create(string shortcutPath, string targetPath, string workingDirectory, string iconPath)
        {
            try
            {
                string folder = Path.GetDirectoryName(shortcutPath);
                if (!string.IsNullOrEmpty(folder))
                {
                    Directory.CreateDirectory(folder);
                }
                Type shellType = Type.GetTypeFromProgID("WScript.Shell");
                if (shellType == null) return;
                dynamic shell = Activator.CreateInstance(shellType);
                dynamic link = shell.CreateShortcut(shortcutPath);
                link.TargetPath = targetPath;
                link.WorkingDirectory = workingDirectory;
                link.IconLocation = iconPath;
                link.Description = "Chaimie Launcher";
                link.Save();
            }
            catch (Exception)
            {
            }
        }

        public static void Delete(string shortcutPath)
        {
            try
            {
                if (File.Exists(shortcutPath))
                {
                    File.SetAttributes(shortcutPath, FileAttributes.Normal);
                    File.Delete(shortcutPath);
                }
            }
            catch (Exception)
            {
            }
        }
    }

    internal static class AppRegistry
    {
        public const string UninstallKey =
            @"Software\Microsoft\Windows\CurrentVersion\Uninstall\ChaimieLauncher";
        public const string AppKey = @"Software\Chaimie\ChaimieLauncher";
        public const string AppPathKey =
            @"Software\Microsoft\Windows\CurrentVersion\App Paths\ChaimieLauncher.exe";

        public static string ReadInstallLocation()
        {
            try
            {
                using (RegistryKey key = Registry.CurrentUser.OpenSubKey(UninstallKey))
                {
                    if (key != null)
                    {
                        return key.GetValue("InstallLocation") as string;
                    }
                }
            }
            catch (Exception)
            {
            }
            return null;
        }

        public static void Write(string installDir, string version)
        {
            string exe = Path.Combine(installDir, "ChaimieLauncher.exe");
            string uninstall = Path.Combine(installDir, "Uninstall.exe");
            string icon = Path.Combine(installDir, "icon.ico");

            long size = 0;
            try
            {
                foreach (FileInfo file in new DirectoryInfo(installDir).GetFiles("*", SearchOption.AllDirectories))
                {
                    size += file.Length;
                }
            }
            catch (Exception)
            {
            }

            using (RegistryKey key = Registry.CurrentUser.CreateSubKey(UninstallKey))
            {
                key.SetValue("DisplayName", "Chaimie Launcher");
                key.SetValue("DisplayVersion", version);
                key.SetValue("Publisher", "Chaimie");
                key.SetValue("InstallLocation", installDir);
                key.SetValue("DisplayIcon", icon);
                key.SetValue("UninstallString", "\"" + uninstall + "\"");
                key.SetValue("QuietUninstallString", "\"" + uninstall + "\" /S");
                key.SetValue("EstimatedSize", (int)Math.Max(1, size / 1024), RegistryValueKind.DWord);
                key.SetValue("NoModify", 1, RegistryValueKind.DWord);
                key.SetValue("NoRepair", 1, RegistryValueKind.DWord);
            }

            using (RegistryKey key = Registry.CurrentUser.CreateSubKey(AppKey))
            {
                key.SetValue("Version", version);
                key.SetValue("InstallLocation", installDir);
            }

            using (RegistryKey key = Registry.CurrentUser.CreateSubKey(AppPathKey))
            {
                key.SetValue(string.Empty, exe);
                key.SetValue("Path", installDir);
            }
        }

        public static void Remove()
        {
            DeleteTree(UninstallKey);
            DeleteTree(AppKey);
            DeleteTree(AppPathKey);
        }

        private static void DeleteTree(string path)
        {
            try
            {
                Registry.CurrentUser.DeleteSubKeyTree(path, false);
            }
            catch (Exception)
            {
            }
        }
    }
}
