package com.darkhole.app;

import java.util.List;

public class TestApp {
    public static void main(String[] args) {
        TestApp app = new TestApp();
        app.hello("Alice");
        int len = app.getLength("Hello");
        System.out.println("Final result: " + len);

        System.out.println("Final result: " + app.foo(new List[] {List.of("1", "2", "3")}));
    }

    public String hello(String name) {
        return "Hello, " + name + "!";
    }

    public int getLength(String s) {
        return s.length();
    }

    public String foo(List<String>[] l) {
        return l[0].getFirst();
    } 
}