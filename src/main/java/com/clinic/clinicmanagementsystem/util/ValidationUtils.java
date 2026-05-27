package com.clinic.clinicmanagementsystem.util;

import java.util.Locale;

/**
 * Contains small helper methods for validating and normalizing user input.
 */
public class ValidationUtils {
    private ValidationUtils() {
    }

    /**
     * Converts Greek and Greeklish text into a simple comparable search form.
     */
    public static String normalizeForSmartSearch(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        String cleanedText = removeGreekAccents(text).toLowerCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < cleanedText.length(); i++) {
            char current = cleanedText.charAt(i);
            char next = i + 1 < cleanedText.length() ? cleanedText.charAt(i + 1) : '\0';

            String pairText = transliteratePair(current, next);
            if (!pairText.isEmpty()) {
                builder.append(pairText);
                i++;
                continue;
            }

            if (Character.isLetterOrDigit(current)) {
                builder.append(transliterateCharacter(current));
            } else if (Character.isWhitespace(current)
                    && builder.length() > 0
                    && builder.charAt(builder.length() - 1) != ' ') {
                builder.append(' ');
            }
        }

        return builder.toString().trim().replaceAll("\\s+", " ");
    }

    /**
     * Normalizes an ID search so formatted IDs and partial numeric parts can be compared safely.
     */
    public static String normalizeForIdSearch(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        String cleanedText = removeGreekAccents(text).toUpperCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < cleanedText.length(); i++) {
            char current = cleanedText.charAt(i);
            if (Character.isLetterOrDigit(current)) {
                builder.append(current);
            }
        }

        return builder.toString();
    }

    private static String removeGreekAccents(String text) {
        return text
                .replace('\u03AC', '\u03B1')
                .replace('\u03AD', '\u03B5')
                .replace('\u03AE', '\u03B7')
                .replace('\u03AF', '\u03B9')
                .replace('\u03CA', '\u03B9')
                .replace('\u0390', '\u03B9')
                .replace('\u03CC', '\u03BF')
                .replace('\u03CD', '\u03C5')
                .replace('\u03CB', '\u03C5')
                .replace('\u03B0', '\u03C5')
                .replace('\u03CE', '\u03C9')
                .replace('\u0386', '\u0391')
                .replace('\u0388', '\u0395')
                .replace('\u0389', '\u0397')
                .replace('\u038A', '\u0399')
                .replace('\u03AA', '\u0399')
                .replace('\u038C', '\u039F')
                .replace('\u038E', '\u03A5')
                .replace('\u03AB', '\u03A5')
                .replace('\u038F', '\u03A9');
    }

    private static String transliteratePair(char current, char next) {
        String pair = "" + current + next;

        return switch (pair) {
            case "\u03B1\u03B9" -> "e";
            case "\u03B5\u03B9", "\u03BF\u03B9", "\u03C5\u03B9" -> "i";
            case "\u03BF\u03C5" -> "ou";
            case "\u03B1\u03C5" -> "av";
            case "\u03B5\u03C5" -> "ev";
            case "\u03B3\u03B3" -> "ng";
            case "\u03B3\u03BA" -> "gk";
            case "\u03BC\u03C0" -> "b";
            case "\u03BD\u03C4" -> "d";
            case "\u03C4\u03C3" -> "ts";
            case "\u03C4\u03B6" -> "tz";
            case "th" -> "th";
            case "ch" -> "x";
            case "ps" -> "ps";
            default -> "";
        };
    }

    private static String transliterateCharacter(char character) {
        return switch (character) {
            case '\u03B1' -> "a";
            case '\u03B2', 'b' -> "v";
            case '\u03B3' -> "g";
            case '\u03B4' -> "d";
            case '\u03B5' -> "e";
            case '\u03B6' -> "z";
            case '\u03B7' -> "i";
            case '\u03B8' -> "th";
            case '\u03B9' -> "i";
            case '\u03BA', 'c' -> "k";
            case '\u03BB' -> "l";
            case '\u03BC' -> "m";
            case '\u03BD' -> "n";
            case '\u03BE' -> "ks";
            case '\u03BF', '\u03C9', 'w' -> "o";
            case '\u03C0' -> "p";
            case '\u03C1' -> "r";
            case '\u03C3', '\u03C2' -> "s";
            case '\u03C4' -> "t";
            case '\u03C5', 'y', 'u' -> "i";
            case '\u03C6' -> "f";
            case '\u03C7', 'x' -> "x";
            case '\u03C8' -> "ps";
            default -> String.valueOf(character);
        };
    }
}