package com.darkhole.agent;

import net.bytebuddy.implementation.bind.annotation.*;

import java.lang.reflect.InaccessibleObjectException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.builder.RecursiveToStringStyle;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;

public class MethodInterceptor {
    private static final ThreadLocal<CallNode> currentCallNode = new ThreadLocal<>();

    private static String toDebugString(Object o) {
        if (o == null) {
            return "null";
        }

        if (ClassUtils.isPrimitiveWrapper(o.getClass())) {
            return o.toString();
        }

        if (String.class.equals(o.getClass())) {
            return "\"" + o.toString() + "\"";
        }

        try {
            return ReflectionToStringBuilder.toString(o, RecursiveToStringStyle.JSON_STYLE);
        } catch(InaccessibleObjectException e) {
            return o.toString();
        }
    }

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
                .map(MethodInterceptor::toDebugString)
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
                System.out.println(result.getClass().getName());
                cn.result = toDebugString(result);
            } else {
                cn.result = "null";
            }
            return result;
        } catch (Error e) {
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