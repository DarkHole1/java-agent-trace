package com.darkhole.agent;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.matcher.ElementMatchers;
import net.bytebuddy.utility.JavaModule;

import java.lang.instrument.Instrumentation;

public class MethodTracerAgent {
    public static void premain(String args, Instrumentation inst) {
        AgentBuilder agentBuilder = new AgentBuilder.Default()
                .ignore(ElementMatchers.none())
                .with(AgentBuilder.RedefinitionStrategy.RETRANSFORMATION)
                .with(new AgentBuilder.Listener.Adapter() {
                    @Override
                    public void onTransformation(TypeDescription typeDescription,
                            ClassLoader classLoader,
                            JavaModule module,
                            boolean loaded,
                            DynamicType dynamicType) {
                        System.err.println(
                                "[AGENT] ✓ Transformed: " + typeDescription.getName());
                    }

                    @Override
                    public void onError(String typeName, ClassLoader classLoader,
                            JavaModule module, boolean loaded, Throwable throwable) {
                        System.err.println("[AGENT] ✗ Failed: " + typeName);
                        throwable.printStackTrace();
                    }
                });

        agentBuilder
                .type(ElementMatchers.is(Runtime.class))
                .transform((builder, type, classLoader, module,
                        protectionDomain) -> builder.visit(Advice.to(RuntimeExitAdvice.class)
                                .on(ElementMatchers.named("exit")
                                        .and(ElementMatchers.takesArguments(
                                                int.class))
                                        .and(ElementMatchers.not(ElementMatchers
                                                .isStatic())))))
                .installOn(inst);

        agentBuilder
                .type(ElementMatchers.is(Thread.class))
                .transform((builder, type, classLoader, module,
                        protectionDomain) -> builder.visit(Advice.to(ThreadRunAdvice.class)
                                .on(ElementMatchers.named("run"))))
                .installOn(inst);

        // AgentBuilder.RedefinitionStrategy redefinitionStrategy = 
        // AgentBuilder.RedefinitionStrategy.RETRANSFORMATION
        //     .with(AgentBuilder.RedefinitionStrategy.DiscoveryStrategy.Reiterating.INSTANCE);

        new AgentBuilder.Default()
                // .with(AgentBuilder.InitializationStrategy.NoOp.INSTANCE)
                // .with(TypeStrategy.Default.REDEFINE)
                // .with(RedefinitionStrategy.RETRANSFORMATION)
                // .with(DiscoveryStrategy.Reiterating.INSTANCE)
                .with(new AgentBuilder.Listener.Adapter() {
                    @Override
                    public void onDiscovery(String typeName, ClassLoader classLoader,
                            JavaModule module, boolean loaded) {
                        // System.err.println("[AGENT] → Discovered: " + typeName +
                        //         " (loaded: " + loaded + ", CL: " + classLoader + ")");
                    }

                    @Override
                    public void onTransformation(TypeDescription typeDescription,
                            ClassLoader classLoader,
                            JavaModule module,
                            boolean loaded,
                            DynamicType dynamicType) {
                        System.err.println("[AGENT] ✓ Transformed: " + typeDescription.getName());
                    }

                    @Override
                    public void onError(String typeName, ClassLoader classLoader,
                            JavaModule module, boolean loaded, Throwable throwable) {
                        System.err.println("[AGENT] ✗ Failed: " + typeName);
                        throwable.printStackTrace();
                    }

                    @Override
                    public void onComplete(String typeName, ClassLoader classLoader,
                            JavaModule module, boolean loaded) {
                        // System.err.println("[AGENT] • Complete: " + typeName);
                    }
                })
                .type(ElementMatchers.nameStartsWith("com.darkhole.app"))
                .transform((builder, type, classLoader, module, protection) -> builder
                        .method(ElementMatchers.any())
                        .intercept(net.bytebuddy.implementation.MethodDelegation
                                .to(MethodInterceptor.class)))
                .installOn(inst);
    }
}