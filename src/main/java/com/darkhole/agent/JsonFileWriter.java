package com.darkhole.agent;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class JsonFileWriter {
    private static final String OUTPUT_FILE = "call_tree.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static void writeNodeToJson(String rootFunctionName, CallNode node) {
        // Read existing JSON file if it exists
        JsonObject existingData = readExistingJson();
        
        // Add the new entry to the existing data
        String nodeJson = node.toJson();
        existingData.addProperty(rootFunctionName, nodeJson);
        
        // Write the combined data back to the file
        try (FileWriter writer = new FileWriter(OUTPUT_FILE)) {
            gson.toJson(existingData, writer);
        } catch (IOException e) {
            // System.err.println("[AGENT] Error writing to JSON file: " + e.getMessage());
        }
    }

    private static JsonObject readExistingJson() {
        File file = new File(OUTPUT_FILE);
        if (!file.exists()) {
            return new JsonObject();
        }
        
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(OUTPUT_FILE))) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            // System.err.println("[AGENT] Error reading existing JSON file: " + e.getMessage());
            return new JsonObject();
        } catch (JsonSyntaxException e) {
            // System.err.println("[AGENT] Existing JSON file is malformed, starting fresh: " + e.getMessage());
            return new JsonObject();
        }
    }
}