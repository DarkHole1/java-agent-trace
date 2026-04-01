package com.darkhole.agent;

import java.util.List;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class CallNode {
    String className;
    String methodName;
    List<String> arguments;
    String callSiteKey;
    long startTick;
    long endTick;
    String threadName;
    boolean isVoid;
    boolean hasThrownException;
    String resultType;
    String result;
    List<CallNode> children;
    transient CallNode parent;

    private void buildString(StringBuilder sb, int level) {
        String padding = "  ".repeat(level);

        appendField(sb, padding, "className", className);
        appendField(sb, padding, "methodName", methodName);
        appendField(sb, padding, "arguments", arguments != null ? String.join(", ", arguments) : "null");
        appendField(sb, padding, "callSiteKey", callSiteKey);
        appendField(sb, padding, "startTick", startTick);
        appendField(sb, padding, "endTick", endTick);
        appendField(sb, padding, "threadName", threadName);
        appendField(sb, padding, "isVoid", isVoid);
        appendField(sb, padding, "hasThrownException", hasThrownException);
        appendField(sb, padding, "resultType", resultType);
        appendField(sb, padding, "result", result);

        if (children != null) {
            for (CallNode child : children) {
                sb.append("\n");
                child.buildString(sb, level + 1);
            }
        }
    }

    private void appendField(StringBuilder sb, String padding, String name, Object value) {
        sb.append(padding)
                .append(name)
                .append(": ")
                .append(value != null ? value : "null")
                .append("\n");
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        buildString(sb, 0);
        return sb.toString();
    }
    
    public String toJson() {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .excludeFieldsWithModifiers(java.lang.reflect.Modifier.TRANSIENT)
                .create();
        return gson.toJson(this);
    }
}
