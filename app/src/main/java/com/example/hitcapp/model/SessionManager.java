package com.example.hitcapp.model;

public class SessionManager {
    public static int userId = -1;
    public static String email = "";
    public static String firstName = "";
    public static String lastName = "";
    public static String username = "";

    public static void clear() {
        userId = -1;
        email = "";
        firstName = "";
        lastName = "";
        username = "";
    }
}
