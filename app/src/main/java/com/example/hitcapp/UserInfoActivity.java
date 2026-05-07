package com.example.hitcapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hitcapp.model.SessionManager;
import com.google.android.material.button.MaterialButton;

public class UserInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);

        ImageButton btnBack = findViewById(R.id.btnBackUser);
        MaterialButton btnLogout = findViewById(R.id.btnLogoutUser);
        MaterialButton btnChangePassword = findViewById(R.id.btnChangePassword);
        TextView tvUserName = findViewById(R.id.tvUserName);

        // Hiển thị thông tin từ SessionManager
        if (SessionManager.userId != -1) {
            String fullName = SessionManager.firstName + " " + SessionManager.lastName;
            tvUserName.setText(fullName.trim().isEmpty() ? SessionManager.username : fullName);
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                SessionManager.clear();
                Intent intent = new Intent(UserInfoActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }

        if (btnChangePassword != null) {
            btnChangePassword.setOnClickListener(v -> {
                Toast.makeText(this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
            });
        }
    }
}
