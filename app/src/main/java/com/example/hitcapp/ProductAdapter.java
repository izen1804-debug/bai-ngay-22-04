package com.example.hitcapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onAddToCart();
    }

    public ProductAdapter(List<Product> productList) {
        this.productList = productList;
    }

    public ProductAdapter(List<Product> productList, OnProductClickListener listener) {
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(product.getPrice());
        
        if (product.getImage() != null && !product.getImage().isEmpty()) {
            try {
                byte[] decodedString = android.util.Base64.decode(product.getImage(), android.util.Base64.DEFAULT);
                android.graphics.Bitmap decodedByte = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                holder.imgProduct.setImageBitmap(decodedByte);
            } catch (Exception e) {
                holder.imgProduct.setImageResource(R.drawable.ic_launcher_background);
            }
        } else {
            holder.imgProduct.setImageResource(R.drawable.ic_launcher_background);
        }

        // Nút Thêm vào giỏ hàng nhanh
        holder.btnQuickAdd.setOnClickListener(v -> {
            int userId = com.example.hitcapp.model.SessionManager.userId;
            if (userId == -1) {
                Toast.makeText(v.getContext(), "Vui lòng đăng nhập để thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiCaller apiCaller = new ApiCaller(v.getContext());
            apiCaller.addToCartBackend(userId, product.getId(), 1, new ApiCaller.OnRawResponse() {
                @Override
                public void onSuccess(String response) {
                    CartManager.getInstance().addProduct(product);
                    Toast.makeText(v.getContext(), "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                    if (listener != null) listener.onAddToCart();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(v.getContext(), "Lỗi thêm giỏ hàng: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Nút Mua ngay
        holder.btnQuickBuy.setOnClickListener(v -> {
            int userId = com.example.hitcapp.model.SessionManager.userId;
            if (userId == -1) {
                Toast.makeText(v.getContext(), "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiCaller apiCaller = new ApiCaller(v.getContext());
            apiCaller.addToCartBackend(userId, product.getId(), 1, new ApiCaller.OnRawResponse() {
                @Override
                public void onSuccess(String response) {
                    CartManager.getInstance().addProduct(product);
                    Intent intent = new Intent(v.getContext(), PaymentActivity.class);
                    v.getContext().startActivity(intent);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(v.getContext(), "Lỗi thêm giỏ hàng: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ProductDetailActivity.class);
            intent.putExtra("product", product);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvName, tvPrice;
        View btnQuickAdd;
        MaterialButton btnQuickBuy;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            btnQuickAdd = itemView.findViewById(R.id.btnQuickAdd);
            btnQuickBuy = itemView.findViewById(R.id.btnQuickBuy);
        }
    }
}
