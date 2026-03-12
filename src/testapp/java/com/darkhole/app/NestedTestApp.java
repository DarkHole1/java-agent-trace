package com.darkhole.app;

import java.util.ArrayList;
import java.util.List;

public class NestedTestApp {
    public static void main(String[] args) {
        System.out.println("Starting Nested Test App");
        
        // Test basic method calls
        performBasicOperations();
        
        // Test nested method calls
        performNestedOperations();
        
        // Test recursive calls
        int result = fibonacci(5);
        System.out.println("Fibonacci(5) = " + result);
        
        // Test exception handling
        try {
            performExceptionTest();
        } catch (Exception e) {
            System.out.println("Caught exception: " + e.getMessage());
        }
        
        System.out.println("Nested Test App completed");
    }
    
    private static void performBasicOperations() {
        System.out.println("Performing basic operations...");
        
        // Simple arithmetic
        int sum = add(10, 20);
        System.out.println("Sum: " + sum);
        
        // String operations
        String greeting = createGreeting("World");
        System.out.println(greeting);
        
        // List operations
        List<Integer> numbers = createNumberList(5);
        System.out.println("Numbers: " + numbers);
    }
    
    private static void performNestedOperations() {
        System.out.println("Performing nested operations...");
        
        // Call method that calls other methods
        processData();
        
        // Call method with deep nesting
        calculateComplexResult();
    }
    
    private static int add(int a, int b) {
        return a + b;
    }
    
    private static String createGreeting(String name) {
        return "Hello, " + name + "!";
    }
    
    private static List<Integer> createNumberList(int count) {
        List<Integer> numbers = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            numbers.add(i);
        }
        return numbers;
    }
    
    private static void processData() {
        System.out.println("Processing data...");
        
        // Call multiple methods in sequence
        String data = prepareData();
        String processed = transformData(data);
        saveData(processed);
    }
    
    private static String prepareData() {
        return "raw_data";
    }
    
    private static String transformData(String data) {
        return data.toUpperCase() + "_PROCESSED";
    }
    
    private static void saveData(String data) {
        System.out.println("Saving: " + data);
    }
    
    private static void calculateComplexResult() {
        System.out.println("Calculating complex result...");
        
        // Deep nesting of method calls
        int result = computeResult(
            getFirstValue(),
            getSecondValue(),
            getThirdValue()
        );
        
        System.out.println("Complex result: " + result);
    }
    
    private static int getFirstValue() {
        return multiply(5, 2);
    }
    
    private static int getSecondValue() {
        return divide(20, 4);
    }
    
    private static int getThirdValue() {
        return subtract(15, 3);
    }
    
    private static int computeResult(int a, int b, int c) {
        return add(a, b) * c;
    }
    
    private static int multiply(int a, int b) {
        return a * b;
    }
    
    private static int divide(int a, int b) {
        return a / b;
    }
    
    private static int subtract(int a, int b) {
        return a - b;
    }
    
    private static int fibonacci(int n) {
        if (n <= 1) {
            return n;
        }
        return fibonacci(n - 1) + fibonacci(n - 2);
    }
    
    private static void performExceptionTest() {
        System.out.println("Testing exception handling...");
        
        // This will throw an exception
        int result = divide(10, 0);
        System.out.println("Result: " + result);
    }
}