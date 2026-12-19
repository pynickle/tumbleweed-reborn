package com.euphony.tumbleweed.config;

import java.util.Optional;
import java.util.regex.Pattern;

public record ResourceEntrySpec(boolean isTag, String namespace, String path) {
    private static final Pattern NAMESPACE_PATTERN = Pattern.compile("[a-z0-9_.-]+");
    private static final Pattern PATH_PATTERN = Pattern.compile("[a-z0-9_./-]+");

    public static Optional<ResourceEntrySpec> parse(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }

        boolean tag = trimmed.startsWith("#");
        String body = tag ? trimmed.substring(1) : trimmed;
        int colon = body.indexOf(':');
        if (colon <= 0 || colon != body.lastIndexOf(':') || colon == body.length() - 1) {
            return Optional.empty();
        }

        String namespace = body.substring(0, colon);
        String path = body.substring(colon + 1);
        if (!NAMESPACE_PATTERN.matcher(namespace).matches() || !PATH_PATTERN.matcher(path).matches()) {
            return Optional.empty();
        }

        return Optional.of(new ResourceEntrySpec(tag, namespace, path));
    }

    public String canonical() {
        return (isTag ? "#" : "") + namespace + ":" + path;
    }
}
