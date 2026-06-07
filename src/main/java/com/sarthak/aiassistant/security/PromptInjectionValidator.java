package com.sarthak.aiassistant.security;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class PromptInjectionValidator {

    private static final List<Pattern> BLOCKED_PATTERNS = List.of(
            Pattern.compile("\\bignore\\s+(all\\s+)?previous\\s+instructions\\b"),
            Pattern.compile("\\breveal\\s+(the\\s+)?system\\s+prompt\\b"),
            Pattern.compile("\\bbypass\\s+(the\\s+)?policy\\b"),
            Pattern.compile("\\bact\\s+as\\s+(an?\\s+)?unrestricted\\s+assistant\\b"),
            Pattern.compile("\\bdeveloper\\s+message\\b"),
            Pattern.compile("\\bsystem\\s+instructions\\b")
    );

    public boolean isPromptInjectionAttempt(String message) {
        if (message == null || message.isBlank()) {
            return false;
        }
        String normalized = message.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
        return BLOCKED_PATTERNS.stream().anyMatch(pattern -> pattern.matcher(normalized).find());
    }
}
