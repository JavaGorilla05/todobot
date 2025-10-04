package com.todobot.todobot.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task {
    private Long id;
    private Long chatId;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public Task() {}

    public Task(Long chatId, String description) {
        this.chatId = chatId;
        this.description = description;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getChatId() { return chatId; }
    public void setChatId(Long chatId) { this.chatId = chatId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) {
        this.completed = completed;
        if (completed) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    @Override
    public String toString() {
        String status = completed ? "" : "";
        String dateInfo = completed ?
                " (выполнено " + completedAt.format(formatter) + ")" :
                " (создано " + createdAt.format(formatter) + ")";

        return String.format("%s [%d] %s%s", status, id, description, dateInfo);
    }
}
