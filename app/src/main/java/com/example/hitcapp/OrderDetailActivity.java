package com.example.hitcapp;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    private RecyclerView rvOrderItems;
    private OrderDetailAdapter adapter;
    private TextView tvSubtotal, tvDiscount, tvTotal, tvOrderId, tvOrderTime;
    private DecimalFormat df = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        initViews();
        displayOrderInfo();
        setupRecyclerView();
    }

    private void initViews() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        rvOrderItems = findViewById(R.id.rvOrderItems);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDiscount = findViewById(R.id.tvDiscount);
        tvTotal = findViewById(R.id.tvTotal);
        tvOrderId = findViewById(R.id.tvOrderId);
        tvOrderTime = findViewById(R.id.tvOrderTime);

        btnBack.setOnClickListener(v -> finish());
    }

    private void displayOrderInfo() {
        double total = getIntent().getDoubleExtra("TOTAL_PRICE", 0);
        double subtotal = getIntent().getDoubleExtra("SUBTOTAL", 0);
        double discount = getIntent().getDoubleExtra("DISCOUNT", 0);

        tvSubtotal.setText("₫" + df.format(subtotal));
        tvDiscount.setText("-₫" + df.format(discount));
        tvTotal.setText("₫" + df.format(total));

        // Generate a mock Order ID
        String orderId = "HITC" + System.currentTimeMillis() / 1000;
        tvOrderId.setText(orderId);

        // Display current time as order time
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
        tvOrderTime.setText(sdf.format(new Date()));
    }

    private void setupRecyclerView() {
        List<CartItem> items = CartManager.getInstance().getLastOrderItems();
        adapter = new OrderDetailAdapter(items);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        rvOrderItems.setAdapter(adapter);
    }
}
