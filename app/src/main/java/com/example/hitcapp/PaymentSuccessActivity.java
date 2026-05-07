package com.example.hitcapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.text.DecimalFormat;

public class PaymentSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_success);

        TextView tvTotalPaid = findViewById(R.id.tvTotalPaid);
        MaterialButton btnBackToHome = findViewById(R.id.btnBackToHome);

        // Nhận giá trị tổng tiền từ Intent
        double total = getIntent().getDoubleExtra("TOTAL_PRICE", 0);
        DecimalFormat df = new DecimalFormat("#,###");
        tvTotalPaid.setText("₫" + df.format(total));

        btnBackToHome.setOnClickListener(v -> {
            Intent intent = new Intent(PaymentSuccessActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
