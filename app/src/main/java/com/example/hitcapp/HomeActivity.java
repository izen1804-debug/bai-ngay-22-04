package com.example.hitcapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private List<Product> productList;
    private List<Product> filteredList;
    private ProductAdapter adapter;
    private TextView tvSectionTitle, tvCountdown, tvCartBadge;
    private ViewPager2 viewPagerSlider;
    private Handler sliderHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        tvCountdown = findViewById(R.id.tvCountdown);
        tvCartBadge = findViewById(R.id.tvCartBadge);

        updateCartBadge();
        startCountdown();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_me) {
                startActivity(new Intent(this, UserInfoActivity.class));
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationActivity.class));
            }
            return true;
        });

        // Initialize Slider
        viewPagerSlider = findViewById(R.id.viewPagerSlider);
        if (viewPagerSlider != null) {
            List<Integer> sliderImages = new ArrayList<>();
            sliderImages.add(R.drawable.applewatch);
            sliderImages.add(R.drawable.macbook);
            sliderImages.add(R.drawable.iphone15promax);
            
            SliderAdapter sliderAdapter = new SliderAdapter(sliderImages);
            viewPagerSlider.setAdapter(sliderAdapter);
            
            viewPagerSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    super.onPageSelected(position);
                    sliderHandler.removeCallbacks(sliderRunnable);
                    sliderHandler.postDelayed(sliderRunnable, 3000);
                }
            });
        }

        // Initialize Products from API
        productList = new ArrayList<>();
        filteredList = new ArrayList<>();

        RecyclerView rvProducts = findViewById(R.id.rvProducts);
        if (rvProducts != null) {
            rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
            adapter = new ProductAdapter(filteredList, () -> updateCartBadge());
            rvProducts.setAdapter(adapter);
        }

        ApiCaller apiCaller = new ApiCaller(this);
        apiCaller.getItems("/products/getall", null, new ApiCaller.OnRawResponse() {
            @Override
            public void onSuccess(String response) {
                try {
                    productList.clear();
                    filteredList.clear();

                    JSONArray array = new JSONArray(response);

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);

                        int id = obj.optInt("id");
                        String name = obj.optString("name");
                        String price = obj.optString("price") + "đ";
                        
                        String category = obj.optString("category");
                        if (category.isEmpty()) {
                            JSONObject catObj = obj.optJSONObject("category");
                            if (catObj != null) {
                                category = catObj.optString("name");
                            }
                        }

                        String image = "";
                        JSONObject imageObj = obj.optJSONObject("image");
                        if (imageObj != null) {
                            image = imageObj.optString("image");
                        }

                        Product product = new Product(id, name, price, image, category);
                        productList.add(product);
                    }

                    filteredList.addAll(productList);
                    adapter.notifyDataSetChanged();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(HomeActivity.this, "Lỗi API: " + error, Toast.LENGTH_SHORT).show();
            }
        });

        EditText edtSearch = findViewById(R.id.edtSearch);
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnUserInfo).setOnClickListener(v -> {
            Intent it = new Intent(HomeActivity.this, UserInfoActivity.class);
            startActivity(it);
        });

        findViewById(R.id.btnGoToCart).setOnClickListener(v -> {
            Intent it = new Intent(HomeActivity.this, CartActivity.class);
            startActivity(it);
        });
    }

    private void updateCartBadge() {
        int count = 0;
        List<CartItem> items = CartManager.getInstance().getCartItems();
        for (CartItem item : items) {
            count += item.getQuantity();
        }

        if (count > 0) {
            tvCartBadge.setText(String.valueOf(count));
            tvCartBadge.setVisibility(View.VISIBLE);
        } else {
            tvCartBadge.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
        sliderHandler.postDelayed(sliderRunnable, 3000);
    }

    private void startCountdown() {
        new CountDownTimer(10800000, 1000) {
            public void onTick(long millisUntilFinished) {
                int hours = (int) (millisUntilFinished / (1000 * 60 * 60));
                int minutes = (int) (millisUntilFinished / (1000 * 60)) % 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;
                tvCountdown.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds));
            }
            public void onFinish() {
                tvCountdown.setText("00:00:00");
            }
        }.start();
    }

    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            if (viewPagerSlider != null && viewPagerSlider.getAdapter() != null) {
                int currentItem = viewPagerSlider.getCurrentItem();
                int totalItems = viewPagerSlider.getAdapter().getItemCount();
                viewPagerSlider.setCurrentItem((currentItem + 1) % totalItems);
            }
        }
    };

    @Override
    protected void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    private void filterProducts(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(productList);
        } else {
            for (Product item : productList) {
                if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}
