package com.example.hitcapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        ImageView imgDetail = findViewById(R.id.imgDetail);
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        ImageButton btnBack = findViewById(R.id.btnBackDetail);
        
        View btnAddToCart = findViewById(R.id.btnAddToCart);
        MaterialButton btnBuyNow = findViewById(R.id.btnBuyNow);

        Product product = (Product) getIntent().getSerializableExtra("product");

        if (product != null) {
            tvName.setText(product.getName());
            tvPrice.setText(product.getPrice());
            
            if (product.getImage() != null && !product.getImage().isEmpty()) {
                try {
                    byte[] decodedString = android.util.Base64.decode(product.getImage(), android.util.Base64.DEFAULT);
                    android.graphics.Bitmap decodedByte = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    imgDetail.setImageBitmap(decodedByte);
                } catch (Exception e) {
                    imgDetail.setImageResource(android.R.drawable.ic_menu_report_image);
                }
            }
        }

        btnBack.setOnClickListener(v -> finish());

        setupRelatedProducts(product);

        btnAddToCart.setOnClickListener(v -> {
            if (product != null) {
                int userId = com.example.hitcapp.model.SessionManager.userId;
                if (userId == -1) {
                    Toast.makeText(this, "Vui lòng đăng nhập để thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiCaller apiCaller = new ApiCaller(this);
                apiCaller.addToCartBackend(userId, product.getId(), 1, new ApiCaller.OnRawResponse() {
                    @Override
                    public void onSuccess(String response) {
                        CartManager.getInstance().addProduct(product);
                        Toast.makeText(ProductDetailActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ProductDetailActivity.this, CartActivity.class);
                        startActivity(intent);
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(ProductDetailActivity.this, "Lỗi thêm giỏ hàng: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        btnBuyNow.setOnClickListener(v -> {
            if (product != null) {
                int userId = com.example.hitcapp.model.SessionManager.userId;
                if (userId == -1) {
                    Toast.makeText(this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiCaller apiCaller = new ApiCaller(this);
                apiCaller.addToCartBackend(userId, product.getId(), 1, new ApiCaller.OnRawResponse() {
                    @Override
                    public void onSuccess(String response) {
                        CartManager.getInstance().addProduct(product);
                        Intent intent = new Intent(ProductDetailActivity.this, PaymentActivity.class);
                        startActivity(intent);
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(ProductDetailActivity.this, "Lỗi thêm giỏ hàng: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void setupRelatedProducts(Product currentProduct) {
        if (currentProduct == null) return;
        
        RecyclerView rvRelated = findViewById(R.id.rvRelatedProducts);
        List<Product> relatedProducts = new ArrayList<>();
        rvRelated.setLayoutManager(new GridLayoutManager(this, 2));
        ProductAdapter adapter = new ProductAdapter(relatedProducts);
        rvRelated.setAdapter(adapter);

        ApiCaller apiCaller = new ApiCaller(this);
        apiCaller.getItems("/products/getall", null, new ApiCaller.OnRawResponse() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONArray array = new JSONArray(response);
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);
                        
                        int id = obj.optInt("id");
                        // Không hiện chính sản phẩm đang xem
                        if (id == currentProduct.getId()) continue;
                        
                        String category = obj.optString("category");
                        if (category.isEmpty()) {
                            JSONObject catObj = obj.optJSONObject("category");
                            if (catObj != null) {
                                category = catObj.optString("name");
                            }
                        }

                        // Chỉ lấy sản phẩm cùng category
                        if (category != null && category.equals(currentProduct.getCategoryName())) {
                            String name = obj.optString("name");
                            String price = obj.optString("price") + "đ";
                            String image = "";
                            JSONObject imageObj = obj.optJSONObject("image");
                            if (imageObj != null) {
                                image = imageObj.optString("image");
                            }
                            
                            relatedProducts.add(new Product(id, name, price, image, category));
                        }
                    }
                    adapter.notifyDataSetChanged();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
                Log.e("API_ERROR", "Error fetching related products: " + error);
            }
        });
    }
}
