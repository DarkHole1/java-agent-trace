package com.darkhole.agent;

import net.bytebuddy.asm.Advice;

public class ThreadRunAdvice {
    @Advice.OnMethodEnter
    public static void onEnter() {
        // System.err.println("[AGENT] >>> Thread.run()");
        // Your logic here
    }

    @Advice.OnMethodExit(onThrowable=Throwable.class)
    public static void onExit() {
        // System.err.println("[AGENT] >>> Thread.run() exited");
        try {
            MethodInterceptor.shutdown();
            // MethodAdvice.shutdown();
        } catch(Throwable e) {
            // System.err.println("[AGENT] Error handling shutdown");
        }
        // MethodAdvice.shutdown();
    }
}