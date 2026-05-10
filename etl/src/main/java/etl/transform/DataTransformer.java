package etl.transform;

import java.util.*;

public class DataTransformer {

    // Handle missing / null values
    public String cleanString(String value) {
        if (value == null || value.trim().isEmpty() || value.equalsIgnoreCase("null")) {
            return null;
        }
        return value.trim();
    }

    public Double cleanDouble(String value) {
        try {
            return (value == null || value.trim().isEmpty()) ? null : Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Integer cleanInt(String value) {
        try {
            return (value == null || value.trim().isEmpty()) ? null : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Standardisasi kolom SECTOR (inconsistent format)
    private static final Map<String, String> SECTOR_MAP = new HashMap<>() {{
        put("tech", "Technology");
        put("technology", "Technology");
        put("fin", "Finance");
        put("finance", "Finance");
        put("financial services", "Finance");
        put("med", "Medical");
        put("medical", "Medical");
        put("healthcare", "Medical");
        put("retail", "Retail");
        put("entertainment", "Entertainment");
        put("marketing", "Marketing");
        put("software", "Software");
    }};

    public String standardizeSector(String raw) {
        if (raw == null) return "Unknown";
        String key = raw.trim().toLowerCase();
        return SECTOR_MAP.getOrDefault(key,
               capitalizeFirst(raw.trim())); // fallback: capitalize first letter
    }

    private String capitalizeFirst(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
