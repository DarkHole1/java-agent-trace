package com.darkhole.agent;

import net.bytebuddy.asm.Advice;

public class RuntimeExitAdvice {
    @Advice.OnMethodEnter(suppress = Throwable.class)
    public static void onEnter(@Advice.Argument(0) int status, 
                              @Advice.This Runtime runtime) {
        // System.err.println("[AGENT] >>> Runtime.exit(" + status + ") on " + runtime);
        // Your logic here
    }
}