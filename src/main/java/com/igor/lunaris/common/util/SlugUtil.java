package com.igor.lunaris.common.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;

public class SlugUtil {
    
    public static String generateSlug(String input) {
        if (input == null || input.isBlank()) {
            return UUID.randomUUID().toString();
        }
        
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        String slug = normalized.replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        
        if (slug.isBlank()) {
            return UUID.randomUUID().toString();
        }
        
        return slug + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
