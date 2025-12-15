package com.darkhole.agent;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.matcher.ElementMatchers;

import java.lang.instrument.Instrumentation;

public class MethodTracerAgent {
    public static void premain(String args, Instrumentation inst) {
        System.out.println("Agent loaded!");

        new AgentBuilder.Default()
            .type(ElementMatchers.nameStartsWith("com.darkhole.app"))
            .transform((builder, type, classLoader, module, protection) ->
                builder.method(ElementMatchers.any())
                       .intercept(net.bytebuddy.implementation.MethodDelegation.to(MethodInterceptor.class))
            )
            .installOn(inst);
    }
}