package com.darkhole.agent;

import net.bytebuddy.implementation.bind.annotation.Origin;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import net.bytebuddy.implementation.bind.annotation.SuperCall;

import java.lang.reflect.Method;
import java.util.concurrent.Callable;

public class ThreadRunInterceptor {
    
    @RuntimeType
    public static Object intercept(@Origin Method method, @SuperCall Callable<?> zuper) throws Exception {
        try {
            return zuper.call();
        } finally {
            // Call shutdown when Thread.run completes
            MethodInterceptor.shutdown();
        }
    }
}