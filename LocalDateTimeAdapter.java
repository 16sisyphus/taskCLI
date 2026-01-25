package com.taskCLI;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDateTime;

public class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
    @Override
    public void write(JsonWriter jsonWriter, LocalDateTime localDateTime) throws IOException {
        if (localDateTime == null){
            jsonWriter.nullValue(); // null datetime -> null
        } else {
            jsonWriter.value(localDateTime.toString()); // datetime value -> string
        }
    }

    @Override
    public LocalDateTime read(JsonReader jsonReader) throws IOException {
        if (jsonReader.peek() == null){
            return null;
        }
        return LocalDateTime.parse(jsonReader.nextString());
    }
}
