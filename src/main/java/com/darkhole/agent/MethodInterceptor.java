package com.darkhole.agent;

import net.bytebuddy.implementation.bind.annotation.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

import org.apache.commons.lang3.ArraySorter;
import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.builder.RecursiveToStringStyle;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.apache.commons.lang3.builder.ToStringSummary;

public class MethodInterceptor {
    private static final int MAX_CALL_DEPTH = 15;
    private static final int MAX_CALLS_COUNT = 2000;
    private static final ThreadLocal<CallNode> currentCallNode = new ThreadLocal<>();
    private static final java.util.Map<String, CallNode> rootCallNodes = new java.util.concurrent.ConcurrentHashMap<>();
    private static final ThreadLocal<Long> currentCallDepth = new ThreadLocal<>();
    private static final ThreadLocal<Long> currentCallCount = new ThreadLocal<>();

    private static boolean isSystemClass(String className) {
        return className.startsWith("sun") ||
                className.startsWith("com.sun") ||
                className.startsWith("java.awt");
    }

    private static class MyToStringStyle extends RecursiveToStringStyle {
        private int depth = 1;
        final static int MAX_DEPTH = 2;

        @Override
        protected void appendInternal(final StringBuffer buffer, final String fieldName, final Object value,
                final boolean detail) {
            if (getRegistry().containsKey(value)
                    && !(value instanceof Number || value instanceof Boolean || value instanceof Character)) {
                appendCyclicObject(buffer, fieldName, value);
                return;
            }
            if (value != null) {
                getRegistry().put(value, null);
            }
            try {
                if (value instanceof Collection<?>) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (Collection<?>) value);
                    } else {
                        appendSummarySize(buffer, fieldName, ((Collection<?>) value).size());
                    }
                } else if (value instanceof Map<?, ?>) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (Map<?, ?>) value);
                    } else {
                        appendSummarySize(buffer, fieldName, ((Map<?, ?>) value).size());
                    }
                } else if (value instanceof long[]) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (long[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (long[]) value);
                    }
                } else if (value instanceof int[]) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (int[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (int[]) value);
                    }
                } else if (value instanceof short[]) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (short[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (short[]) value);
                    }
                } else if (value instanceof byte[]) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (byte[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (byte[]) value);
                    }
                } else if (value instanceof char[]) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (char[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (char[]) value);
                    }
                } else if (value instanceof double[]) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (double[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (double[]) value);
                    }
                } else if (value instanceof float[]) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (float[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (float[]) value);
                    }
                } else if (value instanceof boolean[]) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (boolean[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (boolean[]) value);
                    }
                } else if (ObjectUtils.isArray(value)) {
                    if (detail && depth < MAX_DEPTH) {
                        appendDetail(buffer, fieldName, (Object[]) value);
                    } else {
                        appendSummary(buffer, fieldName, (Object[]) value);
                    }
                } else if (detail && depth < MAX_DEPTH) {
                    appendDetail(buffer, fieldName, value);
                } else {
                    appendSummary(buffer, fieldName, value);
                }
            } catch (Exception e) {
                // System.err.println("[AGENT] Exception during stringify: " + e.getMessage());
            } finally {
                if (value != null) {
                    getRegistry().remove(value);
                }
            }
        }

        @Override
        public void appendDetail(final StringBuffer buffer, final String fieldName, final Object value) {
            if (!ClassUtils.isPrimitiveWrapper(value.getClass()) &&
                    !String.class.equals(value.getClass()) &&
                    accept(value.getClass())) {
                this.depth++;
                buffer.append(new MyReflectionToStringBuilder(value, this).toString());
                this.depth--;
            } else {
                super.appendDetail(buffer, fieldName, value);
            }
        }
    }

    private static class MyReflectionToStringBuilder extends ReflectionToStringBuilder {
        public MyReflectionToStringBuilder(final Object object, final ToStringStyle style) {
            super(object, style);
        }

        @Override
        protected void appendFieldsIn(final Class<?> clazz) {
            if (clazz.isArray()) {
                reflectionAppendArray(getObject());
                return;
            }
            final Field[] fields = ArraySorter.sort(clazz.getFields(), Comparator.comparing(Field::getName));
            for (final Field field : fields) {
                final String fieldName = field.getName();
                if (accept(field)) {
                    try {
                        final Object fieldValue = getValue(field);
                        this.append(fieldName, fieldValue,
                                !field.isAnnotationPresent(ToStringSummary.class));
                    } catch (final IllegalAccessException e) {
                        this.append(fieldName, "...", !field.isAnnotationPresent(ToStringSummary.class));
                        // throw new IllegalStateException(e);
                    }
                }
            }
        }

        @Override
        protected boolean accept(Field field) {
            String className = field.getDeclaringClass().getName();
            // String name = field.getType().getName();
            int modifiers = field.getModifiers();

            if (isSystemClass(className)
                    && (Modifier.isPrivate(modifiers) || Modifier.isProtected(modifiers))) {
                return false;
            }

            return super.accept(field);
        }
    }

    private static String toDebugString(Object o) {
        try {
            if (o == null) {
                return "null";
            }

            if (ClassUtils.isPrimitiveWrapper(o.getClass())) {
                return o.toString();
            }

            if (o instanceof String) {
                return "\"" + o.toString() + "\"";
            }

            if (o instanceof List) {
                return "["
                        + ((List<?>) o).stream().map(MethodInterceptor::toDebugString).collect(Collectors.joining(", "))
                        + "]";
            }

            var builder = new MyReflectionToStringBuilder(o, new MyToStringStyle());
            return builder.toString();
        } catch (Exception e) {
            return "???";
        }
    }

    @RuntimeType
    public static Object intercept(
            @Origin Method method,
            @AllArguments Object[] args,
            @SuperCall Callable<Object> callable,
            @Origin Class<?> clazz) throws Exception {
        CallNode prevCallNode = currentCallNode.get();
        long callDepth = 1;
        long callCount = 1;

        if (prevCallNode != null) {
            callDepth = currentCallDepth.get() + 1;
            callCount = currentCallCount.get() + 1;
        }

        if (callCount > MAX_CALLS_COUNT || callDepth > MAX_CALL_DEPTH) {
            // System.out.println("[AGENT] Limit reached in method " +
            // clazz.getName() + ":" + method.getName());
            return callable.call();
        }

        // System.out.println("[AGENT] Intercepted method " +
        // clazz.getName() + ":" + method.getName() + "(cd=" + callDepth + " cc=" +
        // callCount + ")");

        currentCallCount.set(callCount);
        currentCallDepth.set(callDepth);

        StackWalker.StackFrame caller = StackWalker
                .getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                .walk(frames -> frames
                        .skip(2)
                        .findFirst()
                        .orElse(null));

        CallNode cn = new CallNode();

        cn.className = clazz.getName();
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
        cn.parent = prevCallNode;

        currentCallNode.set(cn);

        try {
            cn.startTick = System.nanoTime();
            Object result = callable.call();
            cn.result = toDebugString(result);
            return result;
        } catch (Throwable e) {
            cn.hasThrownException = true;
            throw e;
        } finally {
            cn.endTick = System.nanoTime();

            if (cn.parent != null) {
                cn.parent.children.add(cn);
                currentCallNode.set(cn.parent);
                currentCallDepth.set(callDepth - 1);
            } else {
                // Store root call node in static map for shutdown hook access
                rootCallNodes.put(Thread.currentThread().getName(), cn);
                currentCallNode.remove();
                currentCallCount.remove();
                currentCallDepth.remove();
                // System.err.println("[AGENT] Dumping graph at " +
                // clazz.getName() + ":" + method.getName());
                String rootFunctionName = cn.className + ":" + cn.methodName;
                JsonFileWriter.writeNodeToJson(rootFunctionName, cn);
            }
        }
    }

    public static void shutdown() {
        // System.out.println("[AGENT] Exiting");
        CallNode current = currentCallNode.get();

        if (current != null) {
            if (current.endTick == 0) {
                current.endTick = System.nanoTime();
            }

            CallNode parent = current.parent;
            while (parent != null) {
                if (parent.endTick == 0) {
                    parent.endTick = System.nanoTime();
                }
                if (!parent.children.contains(current)) {
                    parent.children.add(current);
                }
                current = parent;
                parent = current.parent;
            }

            String rootFunctionName = current.className + ":" + current.methodName;
            JsonFileWriter.writeNodeToJson(rootFunctionName, current);
            currentCallNode.remove();
        } else {
            String threadName = Thread.currentThread().getName();
            CallNode root = rootCallNodes.get(threadName);
            if (root != null) {
                updateEndTimes(root);
                String rootFunctionName = root.className + ":" + root.methodName;
                JsonFileWriter.writeNodeToJson(rootFunctionName, root);
                rootCallNodes.remove(threadName);
            }
        }
    }

    private static void updateEndTimes(CallNode node) {
        if (node.endTick == 0) {
            node.endTick = System.nanoTime();
        }
        for (CallNode child : node.children) {
            updateEndTimes(child);
        }
    }
}