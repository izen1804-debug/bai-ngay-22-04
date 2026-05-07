package com.example.hitcapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        TextInputEditText edtEmail = findViewById(R.id.edtEmail);
        TextInputEditText edtPassword = findViewById(R.id.edtPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        TextView btnRegister = findViewById(R.id.btnRegister);
        TextView tvForgetPassword = findViewById(R.id.tvForgetPassword);

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiCaller apiCaller = new ApiCaller(this);
            apiCaller.login(email, password, new ApiCaller.OnRawResponse() {
                @Override
                public void onSuccess(String response) {
                    try {
                        JSONObject userObj = new JSONObject(response);
                        // Lưu thông tin vào SessionManager
                        com.example.hitcapp.model.SessionManager.userId = userObj.optInt("id");
                        com.example.hitcapp.model.SessionManager.email = userObj.optString("emailId");
                        com.example.hitcapp.model.SessionManager.firstName = userObj.optString("firstName");
                        com.example.hitcapp.model.SessionManager.lastName = userObj.optString("lastName");
                        com.example.hitcapp.model.SessionManager.username = userObj.optString("userName");
                        
                        Toast.makeText(MainActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        Intent it = new Intent(MainActivity.this, HomeActivity.class);
                        startActivity(it);
                        finish();
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Lỗi xử lý dữ liệu người dùng", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, "Tài khoản không tồn tại hoặc mật khẩu sai", Toast.LENGTH_LONG).show();
                }
            });
        });

        btnRegister.setOnClickListener(v -> {
            Intent it = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(it);
        });

        tvForgetPassword.setOnClickListener(v -> {
            Intent it = new Intent(MainActivity.this, ForgetPasswordActivity.class);
            startActivity(it);
        });
    }
}