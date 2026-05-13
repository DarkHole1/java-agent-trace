package com.darkhole.agent;

import net.bytebuddy.implementation.bind.annotation.*;
import java.lang.reflect.Method;
import java.util.concurrent.Callable;

public class TestSuiteInterceptor {
    @RuntimeType
    public static Object intercept(
            @Argument(0) Method testMethod,
            @SuperCall Callable<Object> callable) throws Exception {
        boolean result = (boolean)callable.call() 
            && !testMethod.getName().contains("$original$")
            && !testMethod.getName().contains("$accessor$");
        // System.err.println("[AGENT] isTestMethod call for " + testMethod.getName() + " returns " + result);
        return result;
    }
}