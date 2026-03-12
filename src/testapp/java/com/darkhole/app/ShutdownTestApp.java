package com.darkhole.app;

import java.util.List;
import java.util.ArrayList;

public class ShutdownTestApp {
    public static void main(String[] args) {
        System.out.println("Starting shutdown test...");
        hello("World");
        System.out.println("Test completed, exiting...");
    }

    public static String hello(String name) {
        return "Hello, " + name + "!";
    }
}