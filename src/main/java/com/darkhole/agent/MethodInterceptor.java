package com.darkhole.agent;

import net.bytebuddy.implementation.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

public class MethodInterceptor {
    private static final ThreadLocal<CallNode> currentCallNode = new ThreadLocal<>();

    @RuntimeType
    public static Object intercept(
            @Origin Method method,
            @AllArguments Object[] args,
            @SuperCall Callable<Object> callable) throws Exception {

        CallNode prevCallNode = currentCallNode.get();

        StackWalker.StackFrame caller = StackWalker
                .getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                .walk(frames -> frames
                        .skip(2)
                        .findFirst()
                        .orElse(null));

        CallNode cn = new CallNode();

        cn.className = method.getDeclaringClass().getName();
        cn.methodName = method.getName();
        cn.arguments = Arrays.stream(args)
                .map(Object::toString)
                .collect(Collectors.toList());
        if (caller != null) {
            cn.callSiteKey = caller.getFileName() + ":" + caller.getLineNumber();
        } else { 
            cn.callSiteKey = "";
        }
        cn.threadName = Thread.currentThread().getName();
        cn.isVoid = method.getReturnType() == Void.TYPE;
        cn.resultType = method.getReturnType().toString();

        cn.children = new ArrayList<>();

        currentCallNode.set(cn);

        try {
            cn.startTick = System.nanoTime();
            Object result = callable.call();
            if (result != null) {
                cn.result = result.toString();
            } else {
                cn.result = "null";
            }
            return result;
        } catch(Error e) {
            cn.hasThrownException = true;
            throw e;
        } finally {
            cn.endTick = System.nanoTime();

            if (prevCallNode != null) {
                prevCallNode.children.add(cn);
                currentCallNode.set(prevCallNode);
            } else {
                currentCallNode.remove();
                System.out.println(cn);
            }
        }
    }
}