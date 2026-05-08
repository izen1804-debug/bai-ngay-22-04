package com.example.hitcapp;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private final List<CartItem> cartItems;
    private List<CartItem> lastOrderItems;

    private CartManager() {
        cartItems = new ArrayList<>();
        lastOrderItems = new ArrayList<>();
    }

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public List<CartItem> getLastOrderItems() {
        return lastOrderItems;
    }

    public void setLastOrderItems(List<CartItem> items) {
        this.lastOrderItems = new ArrayList<>(items);
    }

    public void addProduct(Product product) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getName().equals(product.getName())) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        cartItems.add(new CartItem(product, 1));
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : cartItems) {
            String price = item.getProduct().getPrice()
                    .replace(".", "")
                    .replace("đ", "")
                    .trim();

            if (!price.isEmpty()) {
                total += Double.parseDouble(price) * item.getQuantity();
            }
        }
        return total;
    }

    public void clearCart() {
        cartItems.clear();
    }
}
