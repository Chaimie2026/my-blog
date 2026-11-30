using System;
using System.Collections.Generic;
using System.ComponentModel;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.IO.Compression;
using System.Net;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading;
using System.Windows.Forms;
using Microsoft.Win32;

namespace ChaimieLauncher
{
    internal static class Program
    {
        private const string PrivacyVersion = "2.1";
        private const string TemurinDownload = "https://adoptium.net/temurin/releases/?version=17";
        private const string RuntimeUrl =
            "https://raw.githubusercontent.com/Chaimie2026/chaimie-downloads/main/runtime/chaimie-jre17-win-x64.zip";
        private const string PrivacyUrl = "https://chaimie2026.github.io/my-blog/privacy.html";

        [STAThread]
        private static void Main()
        {
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            ServicePointManager.SecurityProtocol |= SecurityProtocolType.Tls12;

            string baseDir = AppDomain.CurrentDomain.BaseDirectory;
            string jar = Path.Combine(baseDir, "ChaimieDesktop.jar");
            if (!File.Exists(jar))
            {
                jar = Path.Combine(baseDir, "app", "ChaimieDesktop.jar");
            }
            if (!File.Exists(jar))
            {
                ShowMessage(
                    "找不到 ChaimieDesktop.jar。\n请重新安装柴米启动器。\n\n" +
                    "ChaimieDesktop.jar was not found. Please reinstall Chaimie Launcher.",
                    "Chaimie Launcher", MessageBoxIcon.Error);
                return;
            }

            if (IsLauncherRunning())
            {
                return;
            }

            JavaInfo java = FindJava();
            if (java == null || java.Major < 17)
            {
                if (!EnsureJava())
                {
                    return;
                }
                java = FindJava();
                if (java == null || java.Major < 17)
                {
                    ShowMessage(
                        "Java 17 运行时仍未就绪，无法启动柴米启动器。\n\n" +
                        "The Java 17 runtime is still not available, so Chaimie Launcher cannot start.",
                        "Chaimie Launcher", MessageBoxIcon.Error);
                    return;
                }
            }

            try
            {
                ProcessStartInfo start = new ProcessStartInfo(java.JavawPath, "-jar \"" + jar + "\"");
                start.WorkingDirectory = Path.GetDirectoryName(jar);
                start.UseShellExecute = false;
                Process.Start(start);
            }
            catch (Exception ex)
            {
                ShowMessage(
                    "无法启动柴米启动器：\n" + ex.Message +
                    "\n\nCould not start Chaimie Launcher:\n" + ex.Message,
                    "Chaimie Launcher", MessageBoxIcon.Error);
            }
        }

        private static bool EnsureJava()
        {
            if (!IsPrivacyAccepted())
            {
                using (PrivacyDialog dialog = new PrivacyDialog())
                {
                    if (dialog.ShowDialog() != DialogResult.OK)
                    {
                        return false;
                    }
                }
                SaveConsent();
            }

            using (JavaDownloadDialog dialog = new JavaDownloadDialog(LocalRuntimeHome()))
            {
                DialogResult result = dialog.ShowDialog();
                if (result == DialogResult.OK)
                {
                    return true;
                }

                if (result == DialogResult.Cancel)
                {
                    CleanupInstalledFiles();
                    return false;
                }

                if (result == DialogResult.Abort)
                {
                    bool chinese = IsChinese();
                    bool simplified = IsSimplifiedChinese();
                    string message = chinese
                        ? (simplified
                            ? "Java 17 运行时下载失败。\n\n" + (dialog.ErrorMessage ?? "") +
                              "\n\n点击「是」打开 Eclipse Temurin 17 下载页面手动安装；点击「否」退出。"
                            : "Java 17 執行環境下載失敗。\n\n" + (dialog.ErrorMessage ?? "") +
                              "\n\n點擊「是」開啟 Eclipse Temurin 17 下載頁面手動安裝；點擊「否」結束。")
                        : "Could not download the Java 17 runtime.\n\n" + (dialog.ErrorMessage ?? "") +
                          "\n\nClick Yes to open the Eclipse Temurin 17 download page and install it manually, or No to exit.";
                    string title = chinese
                        ? (simplified ? "Java 下载失败" : "Java 下載失敗")
                        : "Java download failed";
                    if (MessageBox.Show(message, title, MessageBoxButtons.YesNo, MessageBoxIcon.Warning) == DialogResult.Yes)
                    {
                        OpenUrl(TemurinDownload);
                    }
                }
                return false;
            }
        }

        private static string LocalRuntimeHome()
        {
            return Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "runtime", "jre-17");
        }

        private static void CleanupInstalledFiles()
        {
            string baseDir = AppDomain.CurrentDomain.BaseDirectory
                .TrimEnd(Path.DirectorySeparatorChar);
            if (!File.Exists(Path.Combine(baseDir, ".chaimie-install")))
            {
                return;
            }

            DeleteShortcut(Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.StartMenu),
                "Programs", "Chaimie Launcher.lnk"));
            DeleteShortcut(Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory),
                "Chaimie Launcher.lnk"));

            DeleteRegistryKey(@"Software\Microsoft\Windows\CurrentVersion\Uninstall\ChaimieLauncher");
            DeleteRegistryKey(@"Software\Chaimie");
            DeleteRegistryKey(@"Software\Microsoft\Windows\CurrentVersion\App Paths\ChaimieLauncher.exe");

            try
            {
                ProcessStartInfo info = new ProcessStartInfo("cmd.exe",
                    "/c ping 127.0.0.1 -n 4 >nul & rmdir /s /q \"" + baseDir + "\"");
                info.CreateNoWindow = true;
                info.UseShellExecute = false;
                info.WindowStyle = ProcessWindowStyle.Hidden;
                Process.Start(info);
            }
            catch (Exception)
            {
            }
        }

        private static void DeleteShortcut(string path)
        {
            try
            {
                if (File.Exists(path))
                {
                    File.SetAttributes(path, FileAttributes.Normal);
                    File.Delete(path);
                }
            }
            catch (Exception)
            {
            }
        }

        private static void DeleteRegistryKey(string path)
        {
            try
            {
                Registry.CurrentUser.DeleteSubKeyTree(path, false);
            }
            catch (Exception)
            {
            }
        }

        private static bool IsLauncherRunning()
        {
            string path = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.UserProfile),
                ".chaimie-desktop", "launcher.lock");
            try
            {
                Directory.CreateDirectory(Path.GetDirectoryName(path));
                using (FileStream stream = new FileStream(path, FileMode.OpenOrCreate,
                    FileAccess.ReadWrite, FileShare.ReadWrite))
                {
                    try
                    {
                        stream.Lock(0, 1);
                        stream.Unlock(0, 1);
                        return false;
                    }
                    catch (IOException)
                    {
                        return true;
                    }
                }
            }
            catch (Exception)
            {
                return false;
            }
        }

        private static bool IsPrivacyAccepted()
        {
            string path = ConsentPath();
            if (!File.Exists(path)) return false;
            bool version = false;
            bool accepted = false;
            foreach (string line in File.ReadAllLines(path))
            {
                string trimmed = line.Trim();
                if (trimmed == "privacy.version=" + PrivacyVersion) version = true;
                if (trimmed == "privacy.accepted=true") accepted = true;
            }
            return version && accepted;
        }

        private static void SaveConsent()
        {
            try
            {
                string path = ConsentPath();
                Directory.CreateDirectory(Path.GetDirectoryName(path));
                File.WriteAllText(path,
                    "privacy.version=" + PrivacyVersion + "\n" +
                    "privacy.accepted=true\n" +
                    "privacy.acceptedAt=" + DateTime.UtcNow.ToString("yyyy-MM-ddTHH:mm:ssZ") + "\n");
            }
            catch (Exception ex)
            {
                Debug.WriteLine("Could not save consent: " + ex.Message);
            }
        }

        private static string ConsentPath()
        {
            return Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.UserProfile),
                ".chaimie-desktop", "consent.properties");
        }

        private static JavaInfo FindJava()
        {
            List<string> candidates = new List<string>();

            string localHome = LocalRuntimeHome();
            string localJavaw = Path.Combine(localHome, "bin", "javaw.exe");
            if (File.Exists(localJavaw))
            {
                int localMajor;
                string localVersion;
                if (TryReadRelease(localJavaw, out localMajor, out localVersion) && localMajor >= 17)
                {
                    return new JavaInfo(localJavaw, Path.Combine(localHome, "bin", "java.exe"),
                        localMajor, localVersion);
                }
            }

            string javaHome = Environment.GetEnvironmentVariable("JAVA_HOME");
            if (!string.IsNullOrEmpty(javaHome))
            {
                AddJavaw(candidates, javaHome);
            }

            foreach (string line in RunCapture("where.exe", "javaw.exe").Split('\n'))
            {
                string path = line.Trim().Trim('"');
                if (File.Exists(path))
                {
                    candidates.Add(path);
                }
            }

            AddRegistryCandidates(candidates);
            AddDirectoryCandidates(candidates);

            HashSet<string> seen = new HashSet<string>(StringComparer.OrdinalIgnoreCase);
            JavaInfo best = null;
            int checkedCount = 0;
            foreach (string javaw in candidates)
            {
                if (string.IsNullOrEmpty(javaw) || !seen.Add(javaw)) continue;
                if (checkedCount++ > 24) break;
                string javaExe = Path.Combine(Path.GetDirectoryName(javaw), "java.exe");
                if (!File.Exists(javaExe)) javaExe = javaw;
                int major;
                string versionText;
                bool known = TryReadRelease(javaw, out major, out versionText);
                if (!known)
                {
                    known = TryReadVersion(javaExe, out major, out versionText);
                }
                if (!known) continue;
                JavaInfo info = new JavaInfo(javaw, javaExe, major, versionText);
                if (best == null || major > best.Major)
                {
                    best = info;
                }
                if (major >= 17)
                {
                    return info;
                }
            }
            return best;
        }

        private static void AddJavaw(List<string> candidates, string home)
        {
            if (string.IsNullOrEmpty(home)) return;
            string javaw = Path.Combine(home, "bin", "javaw.exe");
            if (File.Exists(javaw)) candidates.Add(javaw);
        }

        private static void AddRegistryCandidates(List<string> candidates)
        {
            string[] paths =
            {
                @"SOFTWARE\JavaSoft\Java Runtime Environment",
                @"SOFTWARE\JavaSoft\Java Development Kit",
                @"SOFTWARE\JavaSoft\JRE",
                @"SOFTWARE\JavaSoft\JDK",
                @"SOFTWARE\Eclipse Adoptium\JDK",
                @"SOFTWARE\Eclipse Adoptium\JRE",
                @"SOFTWARE\Eclipse Foundation\JDK",
                @"SOFTWARE\Microsoft\JDK"
            };
            RegistryHive[] hives = { RegistryHive.LocalMachine, RegistryHive.CurrentUser };
            RegistryView[] views = { RegistryView.Registry64, RegistryView.Registry32 };
            foreach (RegistryHive hive in hives)
            {
                foreach (RegistryView view in views)
                {
                    try
                    {
                        using (RegistryKey baseKey = RegistryKey.OpenBaseKey(hive, view))
                        {
                            foreach (string path in paths)
                            {
                                using (RegistryKey root = baseKey.OpenSubKey(path))
                                {
                                    if (root == null) continue;
                                    foreach (string name in root.GetSubKeyNames())
                                    {
                                        using (RegistryKey child = root.OpenSubKey(name))
                                        {
                                            if (child == null) continue;
                                            string home = child.GetValue("JavaHome") as string;
                                            if (string.IsNullOrEmpty(home)) home = child.GetValue("Path") as string;
                                            AddJavaw(candidates, home);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    catch (Exception)
                    {
                    }
                }
            }
        }

        private static void AddDirectoryCandidates(List<string> candidates)
        {
            string user = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
            string localAppData = Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData);
            string pf = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles);
            string pf86 = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86);

            string[] roots =
            {
                pf,
                pf86,
                Path.Combine(localAppData, "Programs"),
                Path.Combine(user, ".jdks"),
                Path.Combine(user, ".gradle", "jdks")
            };

            foreach (string root in roots)
            {
                if (string.IsNullOrEmpty(root) || !Directory.Exists(root)) continue;
                try
                {
                    foreach (string child in Directory.GetDirectories(root))
                    {
                        AddJavaw(candidates, child);
                        if (!LooksLikeJava(Path.GetFileName(child))) continue;
                        try
                        {
                            foreach (string nested in Directory.GetDirectories(child))
                            {
                                AddJavaw(candidates, nested);
                            }
                        }
                        catch (Exception)
                        {
                        }
                    }
                }
                catch (Exception)
                {
                }
            }
        }

        private static bool LooksLikeJava(string name)
        {
            if (string.IsNullOrEmpty(name)) return false;
            string lower = name.ToLowerInvariant();
            string[] hints =
            {
                "java", "jdk", "jre", "adoptium", "temurin", "zulu", "corretto",
                "semeru", "liberica", "bellsoft", "microsoft", "redhat", "openjdk"
            };
            foreach (string hint in hints)
            {
                if (lower.Contains(hint)) return true;
            }
            return false;
        }

        private static bool TryReadRelease(string javawPath, out int major, out string versionText)
        {
            major = 0;
            versionText = "";
            try
            {
                string home = Path.GetDirectoryName(Path.GetDirectoryName(javawPath));
                string release = Path.Combine(home, "release");
                if (!File.Exists(release)) return false;
                foreach (string line in File.ReadAllLines(release))
                {
                    if (!line.StartsWith("JAVA_VERSION=", StringComparison.OrdinalIgnoreCase)) continue;
                    string value = line.Substring("JAVA_VERSION=".Length).Trim().Trim('"');
                    versionText = value;
                    string[] parts = value.Split('.');
                    int first;
                    if (parts.Length > 0 && int.TryParse(parts[0], out first))
                    {
                        if (first == 1 && parts.Length > 1)
                        {
                            int second;
                            if (int.TryParse(parts[1], out second)) major = second;
                        }
                        else
                        {
                            major = first;
                        }
                    }
                    return major > 0;
                }
            }
            catch (Exception)
            {
            }
            return false;
        }

        private static bool TryReadVersion(string javaExe, out int major, out string versionText)
        {
            major = 0;
            versionText = "";
            try
            {
                ProcessStartInfo start = new ProcessStartInfo(javaExe, "-version");
                start.UseShellExecute = false;
                start.CreateNoWindow = true;
                start.RedirectStandardError = true;
                start.RedirectStandardOutput = true;
                using (Process process = Process.Start(start))
                {
                    string error = process.StandardError.ReadToEnd();
                    string output = process.StandardOutput.ReadToEnd();
                    if (!process.WaitForExit(5000))
                    {
                        try { process.Kill(); } catch (Exception) { }
                        return false;
                    }
                    string all = error + "\n" + output;
                    Match quoted = Regex.Match(all, "\"([^\"]+)\"");
                    if (quoted.Success) versionText = quoted.Groups[1].Value;
                    Match match = Regex.Match(all, "version\\s+\"(\\d+)(?:\\.(\\d+))?");
                    if (!match.Success) return false;
                    int first = int.Parse(match.Groups[1].Value);
                    int second = match.Groups[2].Success ? int.Parse(match.Groups[2].Value) : 0;
                    major = first == 1 ? second : first;
                    if (versionText.Length == 0) versionText = first + (second > 0 ? "." + second : "");
                    return major > 0;
                }
            }
            catch (Exception)
            {
                return false;
            }
        }

        private static string RunCapture(string file, string arguments)
        {
            try
            {
                ProcessStartInfo start = new ProcessStartInfo(file, arguments);
                start.UseShellExecute = false;
                start.CreateNoWindow = true;
                start.RedirectStandardOutput = true;
                using (Process process = Process.Start(start))
                {
                    string output = process.StandardOutput.ReadToEnd();
                    process.WaitForExit(4000);
                    return output;
                }
            }
            catch (Exception)
            {
                return "";
            }
        }

        private static bool IsChinese()
        {
            return CurrentCultureName().StartsWith("zh", StringComparison.OrdinalIgnoreCase);
        }

        private static bool IsSimplifiedChinese()
        {
            string culture = CurrentCultureName();
            return culture.StartsWith("zh-CN", StringComparison.OrdinalIgnoreCase)
                || culture.StartsWith("zh-SG", StringComparison.OrdinalIgnoreCase)
                || culture.StartsWith("zh-Hans", StringComparison.OrdinalIgnoreCase);
        }

        private static string CurrentCultureName()
        {
            try
            {
                return Thread.CurrentThread.CurrentUICulture.Name;
            }
            catch (Exception)
            {
                return "en";
            }
        }

        private static void OpenUrl(string url)
        {
            try
            {
                Process.Start(new ProcessStartInfo(url) { UseShellExecute = true });
            }
            catch (Exception ex)
            {
                ShowMessage(url + "\n\n" + ex.Message, "Chaimie Launcher", MessageBoxIcon.Warning);
            }
        }

        private static void ShowMessage(string text, string title, MessageBoxIcon icon)
        {
            MessageBox.Show(text, title, MessageBoxButtons.OK, icon);
        }

        private sealed class JavaInfo
        {
            public readonly string JavawPath;
            public readonly string JavaExePath;
            public readonly int Major;
            public readonly string VersionText;

            public JavaInfo(string javawPath, string javaExePath, int major, string versionText)
            {
                JavawPath = javawPath;
                JavaExePath = javaExePath;
                Major = major;
                VersionText = versionText;
            }
        }

        private sealed class JavaDownloadDialog : Form
        {
            private readonly string targetHome;
            private readonly bool chinese;
            private readonly bool simplified;
            private readonly ProgressBar bar;
            private readonly Label status;
            private readonly Label detail;
            private readonly Button cancelButton;
            private WebClient client;
            private string zipPath;
            private volatile bool cancelled;
            private bool extracting;

            public string ErrorMessage { get; private set; }

            public JavaDownloadDialog(string targetHome)
            {
                this.targetHome = targetHome;
                chinese = IsChinese();
                simplified = IsSimplifiedChinese();
                bool trad = chinese && !simplified;

                Text = chinese
                    ? (trad ? "下載 Java 17 執行環境" : "下载 Java 17 运行环境")
                    : "Downloading Java 17 runtime";
                StartPosition = FormStartPosition.CenterScreen;
                FormBorderStyle = FormBorderStyle.FixedDialog;
                MaximizeBox = false;
                MinimizeBox = false;
                ShowInTaskbar = false;
                ClientSize = new Size(480, 206);
                BackColor = Color.FromArgb(0x12, 0x15, 0x1C);
                ForeColor = Color.FromArgb(0xB9, 0xC1, 0xD0);
                Font = new Font("Microsoft YaHei UI", 9.5f);
                try
                {
                    Icon = Icon.ExtractAssociatedIcon(Application.ExecutablePath);
                }
                catch (Exception)
                {
                }

                Label heading = new Label();
                heading.Text = chinese
                    ? (trad ? "正在準備 Java 17" : "正在准备 Java 17")
                    : "Preparing Java 17";
                heading.Font = new Font("Microsoft YaHei UI", 13f, FontStyle.Bold);
                heading.ForeColor = Color.FromArgb(0xE8, 0xEC, 0xF3);
                heading.AutoSize = false;
                heading.SetBounds(24, 18, 432, 26);

                status = new Label();
                status.Text = chinese
                    ? (trad ? "正在連線 GitHub…" : "正在连接 GitHub…")
                    : "Connecting to GitHub…";
                status.AutoSize = false;
                status.SetBounds(24, 54, 432, 20);

                bar = new ProgressBar();
                bar.Minimum = 0;
                bar.Maximum = 100;
                bar.SetBounds(24, 80, 432, 18);

                detail = new Label();
                detail.Text = "";
                detail.ForeColor = Color.FromArgb(0x8B, 0x94, 0xA7);
                detail.AutoSize = false;
                detail.SetBounds(24, 106, 432, 18);

                cancelButton = new Button();
                cancelButton.Text = chinese ? "取消" : "Cancel";
                cancelButton.SetBounds(372, 148, 84, 30);
                cancelButton.Click += delegate { CancelDownload(); };

                Controls.Add(heading);
                Controls.Add(status);
                Controls.Add(bar);
                Controls.Add(detail);
                Controls.Add(cancelButton);

                Shown += delegate { StartDownload(); };
                FormClosing += OnFormClosing;
            }

            private void StartDownload()
            {
                if (File.Exists(Path.Combine(targetHome, "bin", "javaw.exe")))
                {
                    Finish(DialogResult.OK, null);
                    return;
                }

                zipPath = Path.Combine(Path.GetTempPath(),
                    "chaimie-jre17-" + Guid.NewGuid().ToString("N") + ".zip");
                try
                {
                    client = new WebClient();
                    client.Headers.Add("User-Agent", "ChaimieLauncher/" + BuildInfo.Version);
                    client.DownloadProgressChanged += OnProgress;
                    client.DownloadFileCompleted += OnDownloadCompleted;
                    client.DownloadFileAsync(new Uri(RuntimeUrl), zipPath);
                }
                catch (Exception ex)
                {
                    Fail(ex.Message);
                }
            }

            private void OnProgress(object sender, DownloadProgressChangedEventArgs e)
            {
                if (IsDisposed) return;
                try
                {
                    BeginInvoke((MethodInvoker)delegate
                    {
                        if (IsDisposed) return;
                        bar.Value = Math.Max(0, Math.Min(100, e.ProgressPercentage));
                        status.Text = chinese
                            ? (simplified ? "正在下载 Java 17…" : "正在下載 Java 17…")
                            : "Downloading Java 17…";
                        long received = e.BytesReceived / 1024;
                        long total = e.TotalBytesToReceive > 0 ? e.TotalBytesToReceive / 1024 : 0;
                        detail.Text = total > 0
                            ? string.Format("{0:N0} KB / {1:N0} KB", received, total)
                            : string.Format("{0:N0} KB", received);
                    });
                }
                catch (Exception)
                {
                }
            }

            private void OnDownloadCompleted(object sender, AsyncCompletedEventArgs e)
            {
                if (cancelled)
                {
                    CleanupZip();
                    return;
                }
                if (e.Error != null)
                {
                    CleanupZip();
                    Fail(e.Error.Message);
                    return;
                }
                if (e.Cancelled)
                {
                    CleanupZip();
                    Finish(DialogResult.Cancel, null);
                    return;
                }

                try
                {
                    BeginInvoke((MethodInvoker)delegate
                    {
                        if (IsDisposed) return;
                        extracting = true;
                        cancelButton.Enabled = false;
                        bar.Style = ProgressBarStyle.Marquee;
                        bar.MarqueeAnimationSpeed = 30;
                        status.Text = chinese
                            ? (simplified ? "正在解压 Java 17…" : "正在解壓縮 Java 17…")
                            : "Unpacking Java 17…";
                        detail.Text = chinese
                            ? (simplified ? "首次启动只需准备一次" : "首次啟動只需準備一次")
                            : "Prepared once on first launch";
                    });
                }
                catch (Exception)
                {
                }

                ThreadPool.QueueUserWorkItem(delegate
                {
                    try
                    {
                        InstallRuntime();
                        CleanupZip();
                        Finish(DialogResult.OK, null);
                    }
                    catch (Exception ex)
                    {
                        CleanupZip();
                        Fail(ex.Message);
                    }
                });
            }

            private void InstallRuntime()
            {
                string temp = Path.Combine(Path.GetTempPath(),
                    "chaimie-jre17-extract-" + Guid.NewGuid().ToString("N"));
                try
                {
                    ZipFile.ExtractToDirectory(zipPath, temp);
                    string home = FindJavaHome(temp, 0);
                    if (home == null)
                    {
                        throw new InvalidDataException("The runtime archive does not contain bin\\javaw.exe.");
                    }
                    string runtimeDir = Path.GetDirectoryName(targetHome);
                    Directory.CreateDirectory(runtimeDir);
                    if (Directory.Exists(targetHome))
                    {
                        Directory.Delete(targetHome, true);
                    }
                    Directory.Move(home, targetHome);
                }
                finally
                {
                    try
                    {
                        if (Directory.Exists(temp)) Directory.Delete(temp, true);
                    }
                    catch (Exception)
                    {
                    }
                }
            }

            private static string FindJavaHome(string dir, int depth)
            {
                if (depth > 4) return null;
                if (File.Exists(Path.Combine(dir, "bin", "javaw.exe"))) return dir;
                string[] children;
                try
                {
                    children = Directory.GetDirectories(dir);
                }
                catch (Exception)
                {
                    return null;
                }
                foreach (string child in children)
                {
                    string found = FindJavaHome(child, depth + 1);
                    if (found != null) return found;
                }
                return null;
            }

            private void CancelDownload()
            {
                if (extracting) return;
                cancelled = true;
                cancelButton.Enabled = false;
                try
                {
                    if (client != null) client.CancelAsync();
                }
                catch (Exception)
                {
                }
                Finish(DialogResult.Cancel, null);
            }

            private void OnFormClosing(object sender, FormClosingEventArgs e)
            {
                if (extracting) return;
                cancelled = true;
                try
                {
                    if (client != null) client.CancelAsync();
                }
                catch (Exception)
                {
                }
            }

            private void CleanupZip()
            {
                try
                {
                    if (!string.IsNullOrEmpty(zipPath) && File.Exists(zipPath))
                    {
                        File.Delete(zipPath);
                    }
                }
                catch (Exception)
                {
                }
            }

            private void Fail(string message)
            {
                Finish(DialogResult.Abort, message);
            }

            private void Finish(DialogResult result, string error)
            {
                if (IsDisposed) return;
                try
                {
                    BeginInvoke((MethodInvoker)delegate
                    {
                        ErrorMessage = error;
                        if (!IsDisposed)
                        {
                            DialogResult = result;
                            Close();
                        }
                    });
                }
                catch (Exception)
                {
                }
            }
        }

        private sealed class PrivacyDialog : Form
        {
            private readonly CheckBox agree;

            public PrivacyDialog()
            {
                bool chinese = IsChinese();
                bool simplified = IsSimplifiedChinese();
                bool trad = chinese && !simplified;

                Text = chinese ? (trad ? "隱私政策" : "隐私政策") : "Privacy Policy";
                StartPosition = FormStartPosition.CenterScreen;
                FormBorderStyle = FormBorderStyle.FixedDialog;
                MaximizeBox = false;
                MinimizeBox = false;
                ShowInTaskbar = false;
                ClientSize = new Size(640, 580);
                BackColor = Color.FromArgb(0x12, 0x15, 0x1C);
                ForeColor = Color.FromArgb(0xB9, 0xC1, 0xD0);
                Font = new Font("Microsoft YaHei UI", 9.5f);
                try
                {
                    Icon = Icon.ExtractAssociatedIcon(Application.ExecutablePath);
                }
                catch (Exception)
                {
                }

                Label heading = new Label();
                heading.Text = chinese
                    ? (trad ? "隱私政策 · 先同意，再下載 Java" : "隐私政策 · 先同意，再下载 Java")
                    : "Privacy Policy · agree first, then get Java";
                heading.Font = new Font("Microsoft YaHei UI", 15f, FontStyle.Bold);
                heading.ForeColor = Color.FromArgb(0xE8, 0xEC, 0xF3);
                heading.AutoSize = false;
                heading.SetBounds(24, 20, 592, 32);

                Label sub = new Label();
                sub.Text = chinese
                    ? (trad ? "柴米啟動器 v" + BuildInfo.Version + " · 隱私政策版本 " + PrivacyVersion
                            : "柴米启动器 v" + BuildInfo.Version + " · 隐私政策版本 " + PrivacyVersion)
                    : "Chaimie Launcher v" + BuildInfo.Version + " · Privacy Policy version " + PrivacyVersion;
                sub.ForeColor = Color.FromArgb(0x8B, 0x94, 0xA7);
                sub.AutoSize = false;
                sub.SetBounds(26, 54, 588, 22);

                RichTextBox policy = new RichTextBox();
                policy.ReadOnly = true;
                policy.BorderStyle = BorderStyle.FixedSingle;
                policy.BackColor = Color.FromArgb(0x12, 0x15, 0x1C);
                policy.ForeColor = Color.FromArgb(0xB9, 0xC1, 0xD0);
                policy.Font = new Font("Microsoft YaHei UI", 9f);
                policy.SetBounds(26, 84, 588, 348);
                policy.Text = BuildPolicy(trad, chinese);
                policy.SelectionStart = 0;

                agree = new CheckBox();
                agree.Text = chinese
                    ? (trad ? "我已閱讀並同意《隱私政策》" : "我已阅读并同意《隐私政策》")
                    : "I have read and agree to the Privacy Policy";
                agree.ForeColor = Color.FromArgb(0xE8, 0xEC, 0xF3);
                agree.AutoSize = false;
                agree.SetBounds(26, 444, 588, 24);
                agree.CheckedChanged += delegate { EnableAgree(); };

                LinkLabel fullPolicy = new LinkLabel();
                fullPolicy.Text = chinese
                    ? (trad ? "打開網頁版完整政策" : "打开网页版完整政策")
                    : "Open the full web policy";
                fullPolicy.LinkColor = Color.FromArgb(0x2E, 0xE6, 0xC5);
                fullPolicy.ActiveLinkColor = Color.FromArgb(0x63, 0xF2, 0xD8);
                fullPolicy.LinkBehavior = LinkBehavior.HoverUnderline;
                fullPolicy.AutoSize = false;
                fullPolicy.SetBounds(26, 474, 588, 22);
                fullPolicy.LinkClicked += delegate { OpenUrl(PrivacyUrl); };

                Button confirm = new Button();
                confirm.Text = chinese
                    ? (trad ? "同意並繼續" : "同意并继续")
                    : "Agree and continue";
                confirm.SetBounds(392, 512, 118, 34);
                confirm.Enabled = false;
                confirm.Click += delegate
                {
                    DialogResult = DialogResult.OK;
                    Close();
                };

                Button exit = new Button();
                exit.Text = chinese ? (trad ? "退出" : "退出") : "Exit";
                exit.SetBounds(518, 512, 96, 34);
                exit.Click += delegate
                {
                    DialogResult = DialogResult.Cancel;
                    Close();
                };

                Controls.Add(heading);
                Controls.Add(sub);
                Controls.Add(policy);
                Controls.Add(agree);
                Controls.Add(fullPolicy);
                Controls.Add(confirm);
                Controls.Add(exit);

                agreeTag = confirm;
            }

            private Button agreeTag;
            private void EnableAgree()
            {
                agreeTag.Enabled = agree.Checked;
            }

            private static string BuildPolicy(bool trad, bool chinese)
            {
                if (!chinese)
                {
                    return
                        "Chaimie Launcher is a local desktop launcher. It has no account system, no telemetry, no ads and no tracker.\n\n" +
                        "1. What we never collect\nIt does not upload, sell or share your game data, files, clipboard or browsing history.\n\n" +
                        "2. Data kept on your device\nOnly the privacy consent, interface language and an empty lock file used to prevent multiple instances are stored in %USERPROFILE%\\.chaimie-desktop. Delete that folder to erase everything.\n\n" +
                        "3. Network access\nThe app only contacts GitHub (github.com, raw.githubusercontent.com) to check for updates and, if Java 17 or newer is missing, to download a trimmed Java 17 runtime. It uploads no personal data.\n\n" +
                        "4. Java runtime\nThe installer does not bundle a Java runtime. If Java 17 or newer is not found, the launcher shows this policy first. After you agree, it automatically downloads a trimmed Eclipse Temurin 17 runtime from the official Chaimie downloads repository on GitHub, unpacks it into the launcher's own runtime folder, and uses it. No manual download or system-wide installation is needed.\n\n" +
                        "5. Third parties\nLinks to Discord, Steam, GitHub, YouTube, Twitch and X are handled by your browser and those platforms' own privacy policies.\n\n" +
                        "6. Disclaimer\nThis software is provided as is. Please download it only from the official GitHub repository. The source code is public and can be reviewed.\n\n" +
                        "7. Minors\nUsers under 13 should use this software with a parent or guardian.\n\n" +
                        "Full policy: " + PrivacyUrl;
                }

                if (trad)
                {
                    return
                        "柴米啟動器是純本機的桌面啟動器，沒有帳號系統、沒有遙測、沒有廣告，也不會追蹤你。\n\n" +
                        "一、我們不會收集什麼\n不會上傳、出售或分享你的遊戲紀錄、檔案、剪貼簿或瀏覽資料。\n\n" +
                        "二、本地保存的內容\n只會在你的電腦上保存隱私政策同意狀態、介面語言，以及一個用於避免重複啟動的空鎖定檔，位置是 %USERPROFILE%\\.chaimie-desktop；刪除該資料夾即可全部清除。\n\n" +
                        "三、聯網說明\n軟體只在檢查更新，以及缺少 Java 17+ 時下載精簡執行環境時，連線 GitHub（github.com、raw.githubusercontent.com）；不會上傳個人資料。\n\n" +
                        "四、Java 執行環境\n安裝包不內建 Java 執行環境。若找不到 Java 17 或更新版本，啟動器會先顯示本隱私政策；在你同意後，自動從官方 GitHub 下載倉庫取得精簡的 Eclipse Temurin 17 執行環境，解壓縮到啟動器自己的 runtime 資料夾並直接使用，不需要你手動下載或安裝。\n\n" +
                        "五、第三方連結\nDiscord、Steam、GitHub、YouTube、Twitch、X 等連結會交給瀏覽器處理，適用各平台自己的隱私政策。\n\n" +
                        "六、免責聲明\n本軟體按「現狀」提供。請只從官方 GitHub 倉庫下載；原始碼公開，可自行審查。\n\n" +
                        "七、未成年人\n未滿 13 歲的使用者請在家長或監護人陪同下使用。\n\n" +
                        "完整政策：" + PrivacyUrl;
                }

                return
                    "柴米启动器是纯本机的桌面启动器，没有账号系统、没有遥测、没有广告，也不会追踪你。\n\n" +
                    "一、我们不会收集什么\n不会上传、出售或分享你的游戏记录、文件、剪贴板或浏览数据。\n\n" +
                    "二、本地保存的内容\n只会在你的电脑上保存隐私政策同意状态、界面语言，以及一个用于避免重复启动的空锁定文件，位置是 %USERPROFILE%\\.chaimie-desktop；删除该文件夹即可全部清除。\n\n" +
                    "三、联网说明\n软件只在检查更新，以及缺少 Java 17+ 时下载精简运行环境时，连接 GitHub（github.com、raw.githubusercontent.com）；不会上传个人数据。\n\n" +
                    "四、Java 运行环境\n安装包不内置 Java 运行环境。若找不到 Java 17 或更新版本，启动器会先显示本隐私政策；在你同意后，自动从官方 GitHub 下载仓库取得精简的 Eclipse Temurin 17 运行环境，解压到启动器自己的 runtime 文件夹并直接使用，不需要你手动下载或安装。\n\n" +
                    "五、第三方链接\nDiscord、Steam、GitHub、YouTube、Twitch、X 等链接会交给浏览器处理，适用各平台自己的隐私政策。\n\n" +
                    "六、免责声明\n本软件按「现状」提供。请只从官方 GitHub 仓库下载；源代码公开，可自行审查。\n\n" +
                    "七、未成年人\n未满 13 岁的使用者请在家长或监护人陪同下使用。\n\n" +
                    "完整政策：" + PrivacyUrl;
            }
        }
    }
}
