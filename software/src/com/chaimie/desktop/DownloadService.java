package com.chaimie.desktop;

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;

/** Downloads source packages and the installer into the local app folder. */
public final class DownloadService {
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(12))
            .build();

    private DownloadService() {
    }

    public static Path download(String url, String fileName, Updater.ProgressListener listener)
            throws IOException, InterruptedException {
        Path directory = Path.of(System.getProperty("user.home"),
                ".chaimie-desktop", "downloads");
        Files.createDirectories(directory);
        Path target = directory.resolve(fileName);

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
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
        return target;
    }

    public static void openFolder(Path file) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file.getParent().toFile());
            }
        } catch (IOException ex) {
            System.err.println("Could not open folder: " + ex.getMessage());
        }
    }
}
