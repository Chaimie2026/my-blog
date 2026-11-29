package com.chaimie.desktop;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the website copy bundled inside the launcher and turns it into small HTML fragments. */
public final class ContentStore {
    private static final String SITE = "https://chaimie2026.github.io/my-blog/";
    private static final Pattern HREF = Pattern.compile("href\\s*=\\s*\"([^\"]+)\"");

    private ContentStore() {
    }

    public static String noteBody(I18n.Lang lang, String slug) {
        String page = read("/content/" + lang.code() + "/posts/" + slug + ".html");
        if (page == null) return null;
        String body = between(page, "<div class=\"prose\">", "</div>");
        if (body == null || body.isBlank()) {
            body = between(page, "<article>", "</article>");
        }
        if (body == null) return null;
        return rewriteLinks(body, SITE + "posts/");
    }

    public static String privacyBody(I18n.Lang lang) {
        String page = read("/content/" + lang.code() + "/privacy.html");
        if (page == null) return null;
        int start = page.indexOf("<article class=\"legal\"");
        if (start < 0) start = page.indexOf("<article");
        if (start < 0) return null;
        int openEnd = page.indexOf('>', start);
        int end = page.indexOf("</article>", openEnd);
        if (openEnd < 0 || end < 0) return null;
        return rewriteLinks(page.substring(openEnd + 1, end), SITE);
    }

    public static String privacyUrl(I18n.Lang lang) {
        return switch (lang) {
            case ZH_HANS -> SITE + "cn/privacy.html";
            case EN -> SITE + "en/privacy.html";
            default -> SITE + "privacy.html";
        };
    }

    public static String noteUrl(I18n.Lang lang, String slug) {
        return switch (lang) {
            case ZH_HANS -> SITE + "cn/posts/" + slug + ".html";
            case EN -> SITE + "en/posts/" + slug + ".html";
            default -> SITE + "posts/" + slug + ".html";
        };
    }

    private static String read(String path) {
        try (InputStream in = ContentStore.class.getResourceAsStream(path)) {
            if (in == null) return null;
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            return null;
        }
    }

    private static String between(String text, String startToken, String endToken) {
        int start = text.indexOf(startToken);
        if (start < 0) return null;
        start += startToken.length();
        int end = text.indexOf(endToken, start);
        if (end < 0) return null;
        return text.substring(start, end);
    }

    private static String rewriteLinks(String html, String baseUrl) {
        String cleaned = html.replace("<code class=\"language-html\">", "")
                .replace("<code class=\"language-css\">", "")
                .replace("<code class=\"language-js\">", "")
                .replace("<code>", "")
                .replace("</code>", "");
        Matcher matcher = HREF.matcher(cleaned);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String href = matcher.group(1);
            String lower = href.toLowerCase();
            String replacement = href;
            if (!lower.startsWith("http://") && !lower.startsWith("https://")
                    && !lower.startsWith("mailto:") && !lower.startsWith("#")) {
                String relative = href.startsWith("../") ? href.substring(3) : href;
                replacement = baseUrl + relative;
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement("href=\"" + replacement + "\""));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
