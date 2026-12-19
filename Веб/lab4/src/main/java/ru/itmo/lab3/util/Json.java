package ru.itmo.lab3.util;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;

import java.io.InputStream;
import java.io.Writer;


public final class Json {

    private static final Jsonb JSONB = JsonbBuilder.create(
            new JsonbConfig().withFormatting(false).withNullValues(false));

    private Json() {
    }

    public static String write(Object value) {
        return JSONB.toJson(value);
    }

    public static void write(Object value, Writer writer) {
        JSONB.toJson(value, writer);
    }

    public static <T> T read(String json, Class<T> type) {
        return JSONB.fromJson(json, type);
    }

    public static <T> T read(InputStream input, Class<T> type) {
        return JSONB.fromJson(input, type);
    }
}
