package com.example.hitcapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;

public class CartActivity extends AppCompatActivity {

    private TextView tvTotalPrice;
    private DecimalFormat df = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        RecyclerView rvCart = findViewById(R.id.rvCartItems);
        tvTotalPrice = findViewById(R.id.tvTotalPriceCart);
        ImageButton btnBack = findViewById(R.id.btnBackCart);
        com.google.android.material.button.MaterialButton btnCheckout = findViewById(R.id.btnCheckout);

        btnBack.setOnClickListener(v -> finish());

        // Setup RecyclerView
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        CartAdapter adapter = new CartAdapter(CartManager.getInstance().getCartItems(), new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityChanged() {
                updateTotalPrice();
            }
        });
        rvCart.setAdapter(adapter);

        updateTotalPrice();

        btnCheckout.setOnClickListener(v -> {
            if (CartManager.getInstance().getCartItems().isEmpty()) {
                Toast.makeText(this, "Giỏ hàng của bạn đang trống!", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(CartActivity.this, PaymentActivity.class);
                startActivity(intent);
            }
        });
    }

    private void updateTotalPrice() {
        double total = CartManager.getInstance().getTotalPrice();
        tvTotalPrice.setText("₫" + df.format(total));
    }
}
