package me.starletboh.lunartweaks.client.mods;

import java.util.*;

public class ModSettings {
    private final Map<String, Object> settings = new HashMap<>();
    private Map<String, Object> defaults = new HashMap<>();

    public void saveDefaults() {
        defaults.clear();
        defaults.putAll(settings);
    }

    public void resetToDefaults() {
        settings.clear();
        settings.putAll(defaults);
    }

    public Map<String, Object> getSettings() {
        return Collections.unmodifiableMap(settings);
    }
    public int[][] getColorGrid(String key, int[][] fallback) {
        Object value = settings.get(key);
        if (value instanceof int[][] grid) return grid;
        if (!(value instanceof List<?> list) || list.isEmpty()) return fallback;

        int cols = 0;
        for (Object row : list) {
            if (row instanceof List<?> r) cols = Math.max(cols, r.size());
        }
        if (cols == 0) return fallback;

        int[][] grid = new int[list.size()][cols];
        for (int y = 0; y < list.size(); y++) {
            if (!(list.get(y) instanceof List<?> row)) continue;
            for (int x = 0; x < row.size(); x++) {
                if (row.get(x) instanceof Number n) grid[y][x] = n.intValue();
            }
        }
        return grid;
    }
    public void set(String key, Object value) {
        settings.put(key, value);
    }

    public Object get(String key) {
        return settings.get(key);
    }

    public boolean getBoolean(String key, boolean fallback) {
        Object value = settings.get(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }
    public int getDefaultInt(String key, int fallback) {
        return defaults.get(key) instanceof Number n ? n.intValue() : fallback;
    }
    public int getInt(String key, int fallback) {
        Object value = settings.get(key);
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }

    public String getString(String key, String fallback) {
        Object value = settings.get(key);
        return value instanceof String ? (String) value : fallback;
    }
    public <E extends Enum<E>> E getEnum(String key, E fallback) {
        Object value = settings.get(key);
        Class<E> type = fallback.getDeclaringClass();

        if (type.isInstance(value)) return type.cast(value);

        if (value instanceof String) {
            try {
                return Enum.valueOf(type, (String) value);
            } catch (IllegalArgumentException ignored) {

            }
        }
        return fallback;
    }

    public List<String> getStringList(String key, List<String> fallback) {
        Object value = settings.get(key);
        if (!(value instanceof List)) return fallback;

        List<String> result = new ArrayList<>();
        for (Object item : (List<?>) value) {
            if (item instanceof String) result.add((String) item);
        }
        return result;
    }
}