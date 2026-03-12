package com.darkhole.app;

import java.util.List;

public class TestApp {
    public String bar = "bazz";

    public static void main(String[] args) {
        new Thread(() -> {
            System.out.println("Hello");
        }).start();
        System.out.println("World");
    }
}