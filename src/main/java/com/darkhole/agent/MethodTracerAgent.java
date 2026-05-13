package com.darkhole.agent;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.matcher.ElementMatchers;
import net.bytebuddy.matcher.ElementMatcher.Junction;
import net.bytebuddy.utility.JavaModule;

import java.lang.instrument.Instrumentation;

public class MethodTracerAgent {
    public static void premain(String args, Instrumentation inst) {
        String pkgsString = System.getenv("TRACE_PACKAGE");
        if (pkgsString == null || pkgsString.isEmpty()) {
            System.err.println("[AGENT] No package for tracing found");
            System.exit(1);
        }

        String[] pkgStrings = pkgsString.split(";");
        Junction<TypeDescription> pkgsMatcher = ElementMatchers.none();
        for(String pkg : pkgStrings) {
            pkgsMatcher = pkgsMatcher.or(ElementMatchers.nameStartsWith(pkg));
        }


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
                        // System.err.println(
                        // "[AGENT] ✓ Transformed: " + typeDescription.getName());
                    }

                    @Override
                    public void onError(String typeName, ClassLoader classLoader,
                            JavaModule module, boolean loaded, Throwable throwable) {
                        // System.err.println("[AGENT] ✗ Failed: " + typeName);
                        // throwable.printStackTrace();
                    }
                });

        // agentBuilder
        //         .type(ElementMatchers.is(Runtime.class))
        //         .transform((builder, type, classLoader, module,
        //                 protectionDomain) -> builder.visit(Advice.to(RuntimeExitAdvice.class)
        //                         .on(ElementMatchers.named("exit")
        //                                 .and(ElementMatchers.takesArguments(
        //                                         int.class))
        //                                 .and(ElementMatchers.not(ElementMatchers
        //                                         .isStatic())))))
        //         .installOn(inst);

        agentBuilder
                .type(ElementMatchers.is(Thread.class))
                .transform((builder, type, classLoader, module,
                        protectionDomain) -> builder.visit(Advice.to(ThreadRunAdvice.class)
                                .on(ElementMatchers.named("run"))))
                .installOn(inst);
        
        agentBuilder
                .type(ElementMatchers.named("junit.framework.TestSuite"))
                .transform((builder, type, classLoader, module,
                        protectionDomain) -> builder.method(ElementMatchers.named("isTestMethod"))
                                .intercept(MethodDelegation.to(TestSuiteInterceptor.class)))
                .installOn(inst);

        new AgentBuilder.Default()
                .with(new AgentBuilder.Listener.Adapter() {
                    @Override
                    public void onDiscovery(String typeName, ClassLoader classLoader,
                            JavaModule module, boolean loaded) {
                        // System.err.println("[AGENT] → Discovered: " + typeName +
                        // " (loaded: " + loaded + ", CL: " + classLoader + ")");
                    }

                    @Override
                    public void onTransformation(TypeDescription typeDescription,
                            ClassLoader classLoader,
                            JavaModule module,
                            boolean loaded,
                            DynamicType dynamicType) {
                        // System.err.println("[AGENT] ✓ Transformed: " + typeDescription.getName());
                    }

                    @Override
                    public void onError(String typeName, ClassLoader classLoader,
                            JavaModule module, boolean loaded, Throwable throwable) {
                        // System.err.println("[AGENT] ✗ Failed: " + typeName);
                        // throwable.printStackTrace();
                    }

                    @Override
                    public void onComplete(String typeName, ClassLoader classLoader,
                            JavaModule module, boolean loaded) {
                        // System.err.println("[AGENT] • Complete: " + typeName);
                    }
                })
                // .type(ElementMatchers.nameStartsWith("com.darkhole.app"))
                // .type(ElementMatchers.nameStartsWith("com.example.mathutils"))
                .type(pkgsMatcher)
                .transform((builder, type, classLoader, module, protection) -> builder
                        .method(ElementMatchers.any().and(ElementMatchers.not(ElementMatchers.named("hashCode"))))
                        .intercept(MethodDelegation
                                .to(MethodInterceptor.class)))
                // .transform((builder, type, classLoader, module, protection) -> builder
                // .visit(Advice.to(MethodAdvice.class)
                // .on(ElementMatchers.any()))
                // )
                .installOn(inst);
                
    }
}