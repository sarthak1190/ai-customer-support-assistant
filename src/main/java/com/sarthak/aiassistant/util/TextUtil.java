package com.sarthak.aiassistant.util;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class TextUtil {

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "for", "from", "how", "i", "in", "is",
            "it", "me", "my", "of", "on", "or", "please", "the", "to", "what", "when", "where",
            "which", "who", "why", "with", "you", "your"
    );

    private TextUtil() {
    }

    public static Set<String> keywords(String input) {
        if (input == null || input.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(input.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
                .filter(token -> token.length() >= 3)
                .filter(token -> !STOP_WORDS.contains(token))
                .collect(Collectors.toSet());
    }

    public static String preview(String input, int limit) {
        if (input == null) {
            return "";
        }
        String compact = input.replaceAll("\\s+", " ").trim();
        return compact.length() <= limit ? compact : compact.substring(0, limit) + "...";
    }
}
