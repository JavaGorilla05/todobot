package com.todobot.todobot.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.todobot.todobot.model.Task;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class JsonDataManager {
    private static final String DATA_FILE = "tasks.json";
    private final ObjectMapper objectMapper;

    public JsonDataManager() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public void saveTasks(Map<Long, List<Task>> tasks) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(DATA_FILE), tasks);
            System.out.println("Данные сохранены в " + DATA_FILE);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения данных: " + e.getMessage());
        }
    }

    public Map<Long, List<Task>> loadTasks() {
        try {
            File file = new File(DATA_FILE);
            if (file.exists()) {
                TypeReference<Map<Long, List<Task>>> typeRef = new TypeReference<>() {};
                return objectMapper.readValue(file, typeRef);
            } else {
                System.out.println("Файл данных не найден, создается новый");
            }
        } catch (IOException e) {
            System.err.println("Ошибка загрузки данных: " + e.getMessage());
        }
        return new HashMap<>();
    }
}
