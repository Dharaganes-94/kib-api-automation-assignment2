package com.kib.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;

import java.io.IOException;
import java.util.Iterator;

public final class JsonUtils {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonUtils() {}

    public static JsonNode parse(String json) 
    {
        if (json == null || json.trim().isEmpty()) 
        {
            return MAPPER.nullNode();
        }
        try 
        {
            return MAPPER.readTree(json);
        } catch (IOException e) {
            return TextNode.valueOf(json); 
        }
    }

    public static String pretty(String json) 
    {
        try 
        {
            JsonNode node = parse(json);
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } 
        catch (Exception e) 
        {
            return json;
        }
    }

    public static String findFirstText(String json, String key) 
    {
        JsonNode node = parse(json);
        JsonNode found = findFirst(node, key);
        if (found == null || found.isNull()) 
        {
            return null;
        }
        return found.isValueNode() ? found.asText() : found.toString();
    }

    private static JsonNode findFirst(JsonNode node, String key) 
    {
        if (node == null || node.isNull()) 
        {
            return null;
        }
        if (node.isObject()) 
        {
            JsonNode direct = node.get(key);
            if (direct != null) return direct;

            Iterator<String> fields = node.fieldNames();
            while (fields.hasNext()) {
                String f = fields.next();
                JsonNode child = node.get(f);
                JsonNode nested = findFirst(child, key);
                if (nested != null) return nested;
            }
        }
        if (node.isArray()) 
        {
            for (JsonNode item : node) 
            {
                JsonNode nested = findFirst(item, key);
                if (nested != null) return nested;
            }
        }
        return null;
    }
}
