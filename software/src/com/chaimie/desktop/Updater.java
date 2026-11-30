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
import java.time.Duration;
import java.util.Properties;
import java.util.function.IntConsumer;

/** Reads the small version manifest from the downloads repository on GitHub. */
public final class Updater {
    public static final String MANIFEST_URL =
            "https://raw.githubusercontent.com/Chaimie2026/chaimie-downloads/main/version.properties";

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(12))
            .build();

    private Updater() {
    }

    public record UpdateInfo(String version, String url, String notes) {
    }

    public static UpdateInfo checkForUpdate() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(MANIFEST_URL))
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "ChaimieLauncher/" + ChaimieDesktopApp.VERSION)
                .GET()
                .build();
        HttpResponse<String> response = CLIENT.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("GitHub HTTP " + response.statusCode());
        }
        Properties properties = new Properties();
        properties.load(new StringReader(response.body()));
        String version = properties.getProperty("version", "").trim();
        String url = properties.getProperty("url", "").trim();
        if (version.isEmpty() || url.isEmpty()) {
            throw new IOException("Manifest is missing version or url");
        }
        if (!isNewer(version, ChaimieDesktopApp.VERSION)) {
            return null;
        }
        return new UpdateInfo(version, url, properties.getProperty("notes", "").trim());
    }

    public static Path downloadUpdate(String url, Path target, IntConsumer progress)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofMinutes(5))
                .header("User-Agent", "ChaimieLauncher/" + ChaimieDesktopApp.VERSION)
                .GET()
                .build();
        HttpResponse<InputStream> response = CLIENT.send(request,
                HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() != 200) {
            throw new IOException("GitHub HTTP " + response.statusCode());
        }
        long total = response.headers().firstValueAsLong("Content-Length").orElse(-1L);
        try (InputStream input = response.body();
             OutputStream output = Files.newOutputStream(target)) {
            byte[] buffer = new byte[16384];
            long read = 0;
            int count;
            while ((count = input.read(buffer)) >= 0) {
                output.write(buffer, 0, count);
                read += count;
                if (total > 0 && progress != null) {
                    progress.accept((int) Math.min(100, read * 100 / total));
                }
            }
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
}
