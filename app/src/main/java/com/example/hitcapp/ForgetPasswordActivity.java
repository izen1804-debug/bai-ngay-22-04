package com.example.hitcapp;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ForgetPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        ImageButton btnBack = findViewById(R.id.btnBackForget);
        MaterialButton btnSend = findViewById(R.id.btnSendReset);
        TextInputEditText edtEmail = findViewById(R.id.edtEmailForget);

        btnBack.setOnClickListener(v -> finish());

        btnSend.setOnClickListener(v -> {
            String email = edtEmail.getText().toString();
            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Mã khôi phục đã được gửi tới " + email, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
}
