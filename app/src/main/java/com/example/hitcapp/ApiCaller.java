package com.example.hitcapp;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hitcapp.model.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

public class ApiCaller {
    private static final String BASE_URL = "http://10.0.2.2:8080";
    private final RequestQueue requestQueue;

    public ApiCaller(Context context) {
        requestQueue = Volley.newRequestQueue(context);
    }

    public interface OnRawResponse {
        void onSuccess(String response);
        void onError(String error);
    }

    public void getItems(String endpoint, Map<String, String> params, OnRawResponse callback) {
        String url = BASE_URL + endpoint;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                callback::onSuccess,
                error -> callback.onError(error.toString())
        );

        requestQueue.add(request);
    }

    public void registerUser(User userData, OnRawResponse callback) {
        String url = BASE_URL + "/user/register";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("firstName", userData.getFirstName());
            jsonObject.put("lastName", userData.getLastName());
            jsonObject.put("userName", userData.getUserName());
            jsonObject.put("emailId", userData.getEmailId());
            jsonObject.put("password", userData.getPassword());
            jsonObject.put("active", userData.isActive());
            jsonObject.put("createdTime", userData.getCreatedTime());
        } catch (JSONException e) {
            callback.onError(e.toString());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonObject,
                response -> callback.onSuccess(response.toString()),
                error -> callback.onError(error.toString())
        );

        requestQueue.add(request);
    }

    public void login(String emailId, String password, OnRawResponse callback) {
        String url = BASE_URL + "/user/login";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("emailId", emailId);
            jsonObject.put("password", password);
        } catch (JSONException e) {
            callback.onError(e.toString());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonObject,
                response -> callback.onSuccess(response.toString()),
                error -> callback.onError(error.toString())
        );

        requestQueue.add(request);
    }

    public void addToCartBackend(int userId, int productId, int qty, OnRawResponse callback) {
        String url = BASE_URL + "/products/addtocart/" + userId + "/" + productId + "/" + qty;

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                callback::onSuccess,
                error -> {
                    String msg = "Error";
                    if (error.networkResponse != null) {
                        msg = "Status Code: " + error.networkResponse.statusCode;
                    }
                    callback.onError(msg + " - " + error.toString());
                }
        );

        requestQueue.add(request);
    }
}
