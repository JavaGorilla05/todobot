package com.todobot.todobot.bot;

import com.todobot.todobot.model.Task;
import com.todobot.todobot.service.TaskService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

@Component
public class TodoBot extends TelegramLongPollingBot {
    private final TaskService taskService;

    @Value("${telegram.bot.username}")
    private String botUsername;

    @Value("${telegram.bot.token}")
    private String botToken;

    public TodoBot(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            handleMessage(update.getMessage());
        }
    }

    private void handleMessage(org.telegram.telegrambots.meta.api.objects.Message message) {
        String text = message.getText();
        Long chatId = message.getChatId();
        String userName = message.getFrom().getFirstName();

        try {
            if (text.startsWith("/start")) {
                sendWelcomeMessage(chatId, userName);
            } else if (text.startsWith("/addtask")) {
                addTask(chatId, text);
            } else if (text.startsWith("/tasks")) {
                showTasks(chatId);
            } else if (text.startsWith("/donetask")) {
                markTaskDone(chatId, text);
            } else if (text.startsWith("/deletetask")) {
                deleteTask(chatId, text);
            } else if (text.startsWith("/stats")) {
                showStats(chatId);
            } else if (text.startsWith("/help")) {
                showHelp(chatId);
            } else {
                sendUnknownCommand(chatId);
            }
        } catch (Exception e) {
            sendErrorMessage(chatId);
        }
    }

    private void sendWelcomeMessage(Long chatId, String userName) {
        String text = String.format("""
             Привет, %s! Добро пожаловать в бот-органайзер!
            
            Я помогу тебе управлять задачами. Вот что я умею:
            
             Добавить задачу:
            /addtask [текст задачи]
            
             Посмотреть задачи:
            /tasks - все задачи
            /activetasks - только активные
            
             Отметить выполненной:
            /donetask [номер задачи]
            
            🗑 Удалить задачу:
            /deletetask [номер задачи]
            
             Статистика:
            /stats
            
             Помощь:
            /help
            
            Начни с добавления первой задачи! 
            """, userName);

        sendMessage(chatId, text);
    }

    private void addTask(Long chatId, String text) {
        if (text.length() <= 9) { // "/addtask" = 8 символов + пробел
            sendMessage(chatId, " Используй: /addtask [текст задачи]");
            return;
        }

        String taskDescription = text.substring(9).trim();
        if (taskDescription.isEmpty()) {
            sendMessage(chatId, " Текст задачи не может быть пустым");
            return;
        }

        Task task = taskService.addTask(chatId, taskDescription);
        String response = String.format("Задача добавлена!\n%s", task);
        sendMessage(chatId, response);
    }

    private void showTasks(Long chatId) {
        List<Task> tasks = taskService.getTasks(chatId);

        if (tasks.isEmpty()) {
            sendMessage(chatId, "У тебя пока нет задач. Добавь первую с помощью /addtask");
            return;
        }

        StringBuilder sb = new StringBuilder("Твои задачи:\n\n");
        for (Task task : tasks) {
            sb.append(task).append("\n");
        }

        sendMessage(chatId, sb.toString());
    }

    private void markTaskDone(Long chatId, String text) {
        try {
            Long taskId = Long.parseLong(text.substring(10).trim());
            boolean success = taskService.markTaskCompleted(chatId, taskId);

            if (success) {
                sendMessage(chatId, String.format("Отлично! Задача [%d] выполнена!", taskId));
            } else {
                sendMessage(chatId, " Задача не найдена или уже выполнена");
            }
        } catch (NumberFormatException e) {
            sendMessage(chatId, " Используй: /donetask [номер задачи]");
        }
    }

    private void deleteTask(Long chatId, String text) {
        try {
            Long taskId = Long.parseLong(text.substring(12).trim());
            boolean success = taskService.deleteTask(chatId, taskId);

            if (success) {
                sendMessage(chatId, String.format("🗑 Задача [%d] удалена", taskId));
            } else {
                sendMessage(chatId, " Задача не найдена");
            }
        } catch (NumberFormatException e) {
            sendMessage(chatId, " Используй: /deletetask [номер задачи]");
        }
    }

    private void showStats(Long chatId) {
        String stats = taskService.getStats(chatId);
        sendMessage(chatId, stats);
    }

    private void showHelp(Long chatId) {
        sendWelcomeMessage(chatId, "друг");
    }

    private void sendUnknownCommand(Long chatId) {
        sendMessage(chatId, " Неизвестная команда. Используй /help для списка команд");
    }

    private void sendErrorMessage(Long chatId) {
        sendMessage(chatId, " Произошла ошибка. Попробуй еще раз");
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            System.err.println("Ошибка отправки сообщения: " + e.getMessage());
        }
    }
}
