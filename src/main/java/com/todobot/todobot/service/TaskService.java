package com.todobot.todobot.service;

import com.todobot.todobot.model.Task;
import com.todobot.todobot.util.JsonDataManager;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
    private final Map<Long, List<Task>> userTasks;
    private final AtomicLong taskIdCounter = new AtomicLong(1);
    private final JsonDataManager dataManager;

    public TaskService(JsonDataManager dataManager) {
        this.dataManager = dataManager;
        this.userTasks = dataManager.loadTasks();

        long maxId = userTasks.values().stream()
                .flatMap(List::stream)
                .mapToLong(Task::getId)
                .max()
                .orElse(0);
        taskIdCounter.set(maxId + 1);

        System.out.println("Сервис задач инициализирован. Пользователей: " + userTasks.size());
    }

    public Task addTask(Long chatId, String description) {
        Task task = new Task(chatId, description);
        task.setId(taskIdCounter.getAndIncrement());

        userTasks.computeIfAbsent(chatId, k -> new ArrayList<>()).add(task);
        saveData();
        return task;
    }

    public List<Task> getTasks(Long chatId) {
        return userTasks.getOrDefault(chatId, new ArrayList<>());
    }

    public List<Task> getActiveTasks(Long chatId) {
        return getTasks(chatId).stream()
                .filter(task -> !task.isCompleted())
                .toList();
    }

    // Получить выполненные задачи
    public List<Task> getCompletedTasks(Long chatId) {
        return getTasks(chatId).stream()
                .filter(Task::isCompleted)
                .toList();
    }

    public boolean markTaskCompleted(Long chatId, Long taskId) {
        Optional<Task> task = findTask(chatId, taskId);
        if (task.isPresent() && !task.get().isCompleted()) {
            task.get().setCompleted(true);
            saveData();
            return true;
        }
        return false;
    }

    public boolean deleteTask(Long chatId, Long taskId) {
        List<Task> tasks = userTasks.get(chatId);
        if (tasks != null) {
            boolean removed = tasks.removeIf(task -> task.getId().equals(taskId));
            if (removed) {
                saveData();
            }
            return removed;
        }
        return false;
    }

    public int clearCompletedTasks(Long chatId) {
        List<Task> tasks = userTasks.get(chatId);
        if (tasks != null) {
            int initialSize = tasks.size();
            tasks.removeIf(Task::isCompleted);
            int removedCount = initialSize - tasks.size();
            if (removedCount > 0) {
                saveData();
            }
            return removedCount;
        }
        return 0;
    }

    private Optional<Task> findTask(Long chatId, Long taskId) {
        return getTasks(chatId).stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst();
    }

    public String getStats(Long chatId) {
        List<Task> tasks = getTasks(chatId);
        long total = tasks.size();
        long completed = tasks.stream().filter(Task::isCompleted).count();
        long active = total - completed;

        return String.format(
                " Статистика:\n" +
                        "Всего задач: %d\n" +
                        " Выполнено: %d\n" +
                        " Активных: %d\n" +
                        " Прогресс: %.1f%%",
                total, completed, active,
                total > 0 ? (completed * 100.0 / total) : 0.0
        );
    }

    private void saveData() {
        dataManager.saveTasks(userTasks);
    }

}
