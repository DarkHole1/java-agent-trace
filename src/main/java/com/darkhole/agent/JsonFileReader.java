package com.darkhole.agent;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;

public class JsonFileReader {
    private static final String OUTPUT_FILE = "call_tree.json";
    private static final Gson gson = new GsonBuilder()
            .excludeFieldsWithModifiers(java.lang.reflect.Modifier.TRANSIENT)
            .create();

    /**
     * Reads the entire JSON file as a JsonObject.
     * Returns an empty JsonObject if the file doesn't exist or is malformed.
     */
    public static JsonObject readJsonFromFile() {
        File file = new File(OUTPUT_FILE);
        if (!file.exists()) {
            return new JsonObject();
        }

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(OUTPUT_FILE))) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            // System.err.println("[AGENT] Error reading JSON file: " + e.getMessage());
            return new JsonObject();
        } catch (JsonSyntaxException e) {
            // System.err.println("[AGENT] JSON file is malformed: " + e.getMessage());
            return new JsonObject();
        }
    }

    /**
     * Reads a specific CallNode from the JSON file by its root function name.
     * Returns null if the function name is not found or if there's an error.
     */
    public static CallNode readNodeFromJson(String rootFunctionName) {
        JsonObject data = readJsonFromFile();
        if (!data.has(rootFunctionName)) {
            return null;
        }

        try {
            JsonObject nodeJson = data.getAsJsonObject(rootFunctionName);
            return gson.fromJson(nodeJson, CallNode.class);
        } catch (Exception e) {
            // System.err.println("[AGENT] Error deserializing CallNode: " + e.getMessage());
            return null;
        }
    }

    /**
     * Returns a set of all root function names stored in the JSON file.
     */
    public static Set<String> getAllRootFunctionNames() {
        JsonObject data = readJsonFromFile();
        return data.keySet();
    }

    /**
     * Checks if the JSON file exists and contains data.
     */
    public static boolean hasData() {
        JsonObject data = readJsonFromFile();
        return !data.isEmpty();
    }
}
