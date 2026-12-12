package com.jinloes.behavioral_plugin.web;

import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Private origin and safe classpath resource mapping for bundled offline behavioral tool-window assets.
 */
public final class WebAssets {
    public static final String ORIGIN = "https://behavioral-practice.local";
    public static final String INDEX_URL = ORIGIN + "/index.html";

    private static final Pattern SAFE_PATH = Pattern.compile("^/[a-zA-Z0-9._/-]+$");
    private static final Map<String, String> MIME_TYPES = Map.of(
            ".html", "text/html; charset=utf-8",
            ".js", "application/javascript; charset=utf-8",
            ".css", "text/css; charset=utf-8",
            ".svg", "image/svg+xml");

    private WebAssets() {
    }

    public record Asset(String resourcePath, String mimeType) {
    }

    public static boolean isOwnOrigin(String url) {
        return url != null && url.startsWith(ORIGIN + "/");
    }

    public static Optional<Asset> resolve(String url) {
        if (url == null || !url.startsWith(ORIGIN + "/")) {
            return Optional.empty();
        }
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
        String path = uri.getPath();
        if (path == null || path.contains("..") || !SAFE_PATH.matcher(path).matches()) {
            return Optional.empty();
        }
        for (Map.Entry<String, String> entry : MIME_TYPES.entrySet()) {
            if (path.endsWith(entry.getKey())) {
                return Optional.of(new Asset("/web" + path, entry.getValue()));
            }
        }
        return Optional.empty();
    }
}
