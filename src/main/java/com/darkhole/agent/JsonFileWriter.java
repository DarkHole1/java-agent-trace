package com.darkhole.agent;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JsonFileWriter {
    private static final String OUTPUT_FILE = "call_tree.json";
    private static final Path OUTPUT_DIRECTORY = Paths.get("call_graph");
    private static final Gson gson = new GsonBuilder()
            // .setPrettyPrinting()
            .excludeFieldsWithModifiers(java.lang.reflect.Modifier.TRANSIENT)
            .create();

    public static void writeNodeToJson(String rootFunctionName, CallNode node) {
        try {
            if (!Files.isDirectory(OUTPUT_DIRECTORY)) {
                Files.createDirectory(OUTPUT_DIRECTORY);
            }
        } catch(IOException e) {
            // System.err.println("[AGENT] Error creating file: " + e.getMessage());
            return;
        }

        JsonObject nodeJson = gson.toJsonTree(node).getAsJsonObject();
        Path filePath = Paths.get(OUTPUT_DIRECTORY.toString(), rootFunctionName + ".json");

        try (FileWriter writer = new FileWriter(filePath.toFile())) {
            gson.toJson(nodeJson, writer);
        } catch (IOException e) {
            // System.err.println("[AGENT] Error writing to JSON file: " + e.getMessage());
            return;
        }
    }
}