package com.darkhole.app;

import java.util.List;

public class TestApp {
    public String bar = "bazz";

    static class Foo {
        Foo() {
            System.out.println("Hello");
            bar();
        }

        void bar () {
            System.out.println("World");
        }
    }

    public static void main(String[] args) {
        Foo foo = new Foo();
    }
}