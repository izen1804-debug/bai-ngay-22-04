package com.example.hitcapp;

import java.util.ArrayList;
import java.util.List;

public class WishlistManager {
    private static WishlistManager instance;
    private List<Product> favoriteProducts;

    private WishlistManager() {
        favoriteProducts = new ArrayList<>();
    }

    public static WishlistManager getInstance() {
        if (instance == null) {
            instance = new WishlistManager();
        }
        return instance;
    }

    public void toggleFavorite(Product product) {
        if (isFavorite(product)) {
            removeFavorite(product);
        } else {
            favoriteProducts.add(product);
        }
    }

    public boolean isFavorite(Product product) {
        for (Product p : favoriteProducts) {
            if (p.getName().equals(product.getName())) return true;
        }
        return false;
    }

    private void removeFavorite(Product product) {
        favoriteProducts.removeIf(p -> p.getName().equals(product.getName()));
    }

    public List<Product> getFavoriteProducts() {
        return favoriteProducts;
    }
}
