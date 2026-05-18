package com.currencyapp.service;

import com.currencyapp.model.FavoritePair;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FavoritesService {

    private static final String FAVORITES_FILE = System.getProperty("user.home") +
            File.separator + ".currency-converter" + File.separator + "favorites.json";

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private List<FavoritePair> favorites;

    public FavoritesService() {
        favorites = load();
    }

    public List<FavoritePair> getFavorites() {
        return new ArrayList<>(favorites);
    }

    public boolean addFavorite(FavoritePair pair) {
        if (!favorites.contains(pair) && favorites.size() < 10) {
            favorites.add(pair);
            save();
            return true;
        }
        return false;
    }

    public boolean removeFavorite(FavoritePair pair) {
        boolean removed = favorites.remove(pair);
        if (removed) save();
        return removed;
    }

    public boolean isFavorite(String from, String to) {
        return favorites.contains(new FavoritePair(from, to));
    }

    private void save() {
        try {
            Path path = Paths.get(FAVORITES_FILE);
            Files.createDirectories(path.getParent());
            try (Writer writer = new FileWriter(FAVORITES_FILE)) {
                gson.toJson(favorites, writer);
            }
        } catch (IOException e) {
            System.err.println("Could not save favorites: " + e.getMessage());
        }
    }

    private List<FavoritePair> load() {
        try {
            File file = new File(FAVORITES_FILE);
            if (!file.exists()) return new ArrayList<>();
            try (Reader reader = new FileReader(file)) {
                Type type = new TypeToken<List<FavoritePair>>(){}.getType();
                List<FavoritePair> loaded = gson.fromJson(reader, type);
                return loaded != null ? loaded : new ArrayList<>();
            }
        } catch (IOException e) {
            System.err.println("Could not load favorites: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
