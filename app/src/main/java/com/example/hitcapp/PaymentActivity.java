package com.example.hitcapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.List;

public class PaymentActivity extends AppCompatActivity {

    private double subtotal;
    private double discount = 0;
    private DecimalFormat df = new DecimalFormat("#,###");

    private TextView tvSubtotal, tvDiscount, tvTotalPayment, tvBottomTotal;
    private TextInputEditText edtVoucher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        ImageButton btnBack = findViewById(R.id.btnBackPayment);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDiscount = findViewById(R.id.tvDiscount);
        tvTotalPayment = findViewById(R.id.tvTotalPayment);
        tvBottomTotal = findViewById(R.id.tvBottomTotal);
        edtVoucher = findViewById(R.id.edtVoucher);
        MaterialButton btnApplyVoucher = findViewById(R.id.btnApplyVoucher);
        MaterialButton btnConfirm = findViewById(R.id.btnConfirmPayment);

        btnBack.setOnClickListener(v -> finish());

        // Hiển thị tiền hàng ban đầu
        subtotal = CartManager.getInstance().getTotalPrice();
        updatePricing();

        // Xử lý áp dụng Voucher
        btnApplyVoucher.setOnClickListener(v -> {
            String code = edtVoucher.getText().toString().trim().toUpperCase();
            if (code.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mã giảm giá", Toast.LENGTH_SHORT).show();
                return;
            }

            switch (code) {
                case "10%":
                    discount = subtotal * 0.1;
                    Toast.makeText(this, "Đã áp dụng mã giảm 10%", Toast.LENGTH_SHORT).show();
                    break;
                case "20%":
                    discount = subtotal * 0.2;
                    Toast.makeText(this, "Đã áp dụng mã giảm 20%", Toast.LENGTH_SHORT).show();
                    break;
                case "30%":
                    discount = subtotal * 0.3;
                    Toast.makeText(this, "Đã áp dụng mã giảm 30%", Toast.LENGTH_SHORT).show();
                    break;
                case "40%":
                    discount = subtotal * 0.4;
                    Toast.makeText(this, "Đã áp dụng mã giảm 40%", Toast.LENGTH_SHORT).show();
                    break;
                default:
                    discount = 0;
                    Toast.makeText(this, "Mã giảm giá không hợp lệ", Toast.LENGTH_SHORT).show();
                    break;
            }
            updatePricing();
        });

        btnConfirm.setOnClickListener(v -> {
            double finalTotal = subtotal - discount;
            
            // Lưu lại đơn hàng vừa đặt trước khi xóa giỏ hàng
            CartManager.getInstance().setLastOrderItems(CartManager.getInstance().getCartItems());
            
            // Xóa giỏ hàng cục bộ và chuyển sang màn hình thành công
            CartManager.getInstance().clearCart();
            
            Intent intent = new Intent(PaymentActivity.this, PaymentSuccessActivity.class);
            intent.putExtra("TOTAL_PRICE", finalTotal);
            intent.putExtra("DISCOUNT", discount);
            intent.putExtra("SUBTOTAL", subtotal);
            startActivity(intent);
            finish();
        });
    }

    private void updatePricing() {
        double total = subtotal - discount;
        
        tvSubtotal.setText("₫" + df.format(subtotal));
        tvDiscount.setText("-₫" + df.format(discount));
        tvTotalPayment.setText("₫" + df.format(total));
        tvBottomTotal.setText("₫" + df.format(total));
    }
}
