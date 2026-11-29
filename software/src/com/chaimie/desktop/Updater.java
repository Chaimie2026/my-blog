package com.chaimie.desktop;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Properties;

/** Checks a small manifest on GitHub and downloads a newer desktop jar. */
public final class Updater {
    public static final String MANIFEST_URL =
            "https://raw.githubusercontent.com/Chaimie2026/my-blog/main/downloads/version.properties";

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(12))
            .build();

    private Updater() {
    }

    public record UpdateInfo(String version, String url, String notes, String sha256) {
    }

    public interface ProgressListener {
        void update(int percent, long downloaded, long total);
    }

    public static UpdateInfo checkForUpdate() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(MANIFEST_URL))
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "ChaimieDesktop/" + ChaimieDesktopApp.VERSION)
                .GET()
                .build();
        HttpResponse<String> response = CLIENT.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("GitHub 返回 HTTP " + response.statusCode());
        }
        Properties properties = new Properties();
        properties.load(new StringReader(response.body()));
        String version = properties.getProperty("version", "").trim();
        String url = properties.getProperty("url", "").trim();
        if (version.isEmpty() || url.isEmpty()) {
            throw new IOException("版本清单缺少 version 或 url");
        }
        if (!isNewer(version, ChaimieDesktopApp.VERSION)) {
            return null;
        }
        return new UpdateInfo(version, url,
                properties.getProperty("notes", "").trim(),
                properties.getProperty("sha256", "").trim());
    }

    public static Path download(UpdateInfo info, ProgressListener listener)
            throws IOException, InterruptedException {
        Path directory = Path.of(System.getProperty("user.home"),
                ".chaimie-desktop", "updates");
        Files.createDirectories(directory);
        Path target = directory.resolve("ChaimieDesktop-" + info.version() + ".jar");

        if (Files.isRegularFile(target) && !info.sha256().isEmpty()
                && info.sha256().equalsIgnoreCase(sha256(target))) {
            return target;
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(info.url()))
                .timeout(Duration.ofSeconds(60))
                .header("User-Agent", "ChaimieDesktop/" + ChaimieDesktopApp.VERSION)
                .GET()
                .build();
        HttpResponse<InputStream> response = CLIENT.send(request,
                HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() != 200) {
            throw new IOException("下载失败：HTTP " + response.statusCode());
        }
        long total = response.headers().firstValueAsLong("content-length").orElse(-1);
        long done = 0;
        try (InputStream in = response.body();
             OutputStream out = Files.newOutputStream(target,
                     StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                done += read;
                if (listener != null) {
                    int percent = total > 0 ? (int) Math.min(100, done * 100 / total) : -1;
                    listener.update(percent, done, total);
                }
            }
        }

        if (!info.sha256().isEmpty()
                && !info.sha256().equalsIgnoreCase(sha256(target))) {
            Files.deleteIfExists(target);
            throw new IOException("更新包校验失败，已删除下载文件");
        }
        return target;
    }

    public static boolean isNewer(String remote, String local) {
        String[] a = remote.split("[.-]");
        String[] b = local.split("[.-]");
        int length = Math.max(a.length, b.length);
        for (int i = 0; i < length; i++) {
            int x = i < a.length ? parseInt(a[i]) : 0;
            int y = i < b.length ? parseInt(b[i]) : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.replaceAll("[^0-9].*$", ""));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    public static String sha256(Path file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream in = Files.newInputStream(file)) {
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    digest.update(buffer, 0, read);
                }
            }
            StringBuilder result = new StringBuilder();
            for (byte b : digest.digest()) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IOException("SHA-256 不可用", ex);
        }
    }
}
