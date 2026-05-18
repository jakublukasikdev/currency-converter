package com.currencyapp.util;

import com.currencyapp.model.ExchangeRateResult;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CacheManager {

    private static final String CACHE_DIR = System.getProperty("user.home") +
            File.separator + ".currency-converter" + File.separator + "cache";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public void saveRates(String base, Map<String, Double> rates, LocalDate date) {
        try {
            Files.createDirectories(Paths.get(CACHE_DIR));
            JsonObject obj = new JsonObject();
            obj.addProperty("base", base);
            obj.addProperty("date", date.format(FMT));
            JsonObject ratesJson = new JsonObject();
            rates.forEach((k, v) -> ratesJson.addProperty(k, v));
            obj.add("rates", ratesJson);

            Path file = Paths.get(CACHE_DIR, base + ".json");
            try (Writer writer = new FileWriter(file.toFile())) {
                gson.toJson(obj, writer);
            }

            // Also save to historical cache
            saveHistoricalRate(base, rates, date);
        } catch (IOException e) {
            System.err.println("Cache save error: " + e.getMessage());
        }
    }

    public ExchangeRateResult loadRates(String base) {
        try {
            Path file = Paths.get(CACHE_DIR, base + ".json");
            if (!Files.exists(file)) return null;
            try (Reader reader = new FileReader(file.toFile())) {
                JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();
                LocalDate date = LocalDate.parse(obj.get("date").getAsString(), FMT);
                Map<String, Double> rates = new HashMap<>();
                JsonObject ratesJson = obj.getAsJsonObject("rates");
                ratesJson.entrySet().forEach(e -> rates.put(e.getKey(), e.getValue().getAsDouble()));
                return new ExchangeRateResult(base, date, rates, true);
            }
        } catch (Exception e) {
            System.err.println("Cache load error: " + e.getMessage());
            return new ExchangeRateResult(base, LocalDate.now(), getFallbackRates(), true);
        }
    }

    private void saveHistoricalRate(String base, Map<String, Double> rates, LocalDate date) {
        try {
            Path histDir = Paths.get(CACHE_DIR, "history");
            Files.createDirectories(histDir);
            Path histFile = histDir.resolve(base + "_history.json");

            Map<String, Map<String, Double>> history = loadHistoryFile(histFile);
            history.put(date.format(FMT), rates);

            // Keep only last 90 days
            if (history.size() > 90) {
                String oldest = history.keySet().stream().min(String::compareTo).orElse(null);
                if (oldest != null) history.remove(oldest);
            }

            try (Writer w = new FileWriter(histFile.toFile())) {
                gson.toJson(history, w);
            }
        } catch (IOException e) {
            System.err.println("History save error: " + e.getMessage());
        }
    }

    public Double getHistoricalRate(String from, String to, LocalDate date) {
        try {
            Path histFile = Paths.get(CACHE_DIR, "history", from + "_history.json");
            if (!Files.exists(histFile)) return null;
            Map<String, Map<String, Double>> history = loadHistoryFile(histFile);
            Map<String, Double> dayRates = history.get(date.format(FMT));
            if (dayRates == null) return null;
            double fromRate = dayRates.getOrDefault(from, 1.0);
            double toRate = dayRates.getOrDefault(to, 1.0);
            return toRate / fromRate;
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Map<String, Double>> loadHistoryFile(Path path) {
        if (!Files.exists(path)) return new LinkedHashMap<>();
        try (Reader r = new FileReader(path.toFile())) {
            Type type = new TypeToken<Map<String, Map<String, Double>>>(){}.getType();
            Map<String, Map<String, Double>> loaded = gson.fromJson(r, type);
            return loaded != null ? loaded : new LinkedHashMap<>();
        } catch (IOException e) {
            return new LinkedHashMap<>();
        }
    }

    private Map<String, Double> getFallbackRates() {
        // Hard-coded fallback rates (EUR base) for complete offline mode
        Map<String, Double> fallback = new HashMap<>();
        fallback.put("USD", 1.08);
        fallback.put("PLN", 4.25);
        fallback.put("GBP", 0.86);
        fallback.put("CHF", 0.97);
        fallback.put("EUR", 1.0);
        fallback.put("JPY", 162.0);
        fallback.put("CZK", 25.3);
        fallback.put("NOK", 11.5);
        fallback.put("SEK", 11.2);
        fallback.put("DKK", 7.46);
        return fallback;
    }
}
