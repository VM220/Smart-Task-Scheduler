package com.smarttaskscheduler;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Persistence {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
                    if (json == null || json.getAsString().isEmpty()) return null;
                    return LocalDateTime.parse(json.getAsString(), FMT);
                }
            })
            .registerTypeAdapter(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
                @Override
                public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
                    return new JsonPrimitive(src == null ? "" : src.format(FMT));
                }
            })
            .setPrettyPrinting()
            .create();

    public static void save(File file, List<Task> tasks) throws IOException {
        try (Writer w = new FileWriter(file)) {
            gson.toJson(tasks, w);
        }
    }

    public static List<Task> load(File file) throws IOException {
        try (Reader r = new FileReader(file)) {
            Type t = new TypeToken<List<Task>>() {}.getType();
            return gson.fromJson(r, t);
        }
    }
}
