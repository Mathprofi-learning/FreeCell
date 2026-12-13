package ru.freecell.sim;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Чтение и запись JSON-файлов. О модели ничего не знает. */
public final class Json {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private Json() { }

    /** Записывает объект в файл как JSON. */
    public static void write(Path file, Object value) {
        try { Files.writeString(file, MAPPER.writeValueAsString(value)); }
        catch (IOException e) { throw new UncheckedIOException("не сохранить " + file, e); }
    }

    /** Читает объект из JSON-файла. */
    public static <T> T read(Path file, Class<T> type) {
        try { return MAPPER.readValue(Files.readString(file), type); }
        catch (IOException e) { throw new UncheckedIOException("не прочитать " + file, e); }
    }
}