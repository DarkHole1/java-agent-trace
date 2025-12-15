package com.darkhole.app;

public class TestApp {
    public static void main(String[] args) {
        TestApp app = new TestApp();
        app.hello("Alice");
        int len = app.getLength("Hello");
        System.out.println("Final result: " + len);
    }

    public String hello(String name) {
        return "Hello, " + name + "!";
    }

    public int getLength(String s) {
        return s.length();
    }
}