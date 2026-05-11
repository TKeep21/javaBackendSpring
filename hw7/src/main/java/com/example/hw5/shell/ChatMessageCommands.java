package com.example.hw5.shell;

import com.example.hw5.domain.ChatMessage;
import com.example.hw5.service.ChatMessageService;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.util.List;

@ShellComponent
public class ChatMessageCommands {

    private final ChatMessageService chatMessageService;
    private final CommandSupport commandSupport;

    public ChatMessageCommands(ChatMessageService chatMessageService, CommandSupport commandSupport) {
        this.chatMessageService = chatMessageService;
        this.commandSupport = commandSupport;
    }

    @ShellMethod(key = "message-create", value = "Создать сообщение")
    public String createMessage(
            @ShellOption(value = {"--chat-id", "--chatId"}) Long chatId,
            @ShellOption(value = {"--author-id", "--authorId"}) Long authorId,
            @ShellOption(value = {"--content"}) String content) {
        return commandSupport.execute(() -> "Создано сообщение: " + format(chatMessageService.create(chatId, authorId, content)));
    }

    @ShellMethod(key = "message-get", value = "Получить сообщение по id")
    public String getMessage(@ShellOption(value = {"--id"}) Long id) {
        return commandSupport.execute(() -> "Сообщение: " + format(chatMessageService.getById(id)));
    }

    @ShellMethod(key = "message-list-by-chat", value = "Получить сообщения конкретного чата")
    public String listByChat(@ShellOption(value = {"--chat-id", "--chatId"}) Long chatId) {
        return commandSupport.execute(() -> {
            List<ChatMessage> messages = chatMessageService.getByChatId(chatId);
            if (messages.isEmpty()) {
                return "В чате нет сообщений";
            }
            return messages.stream().map(this::format).reduce((a, b) -> a + System.lineSeparator() + b).orElse("В чате нет сообщений");
        });
    }

    @ShellMethod(key = "message-update", value = "Обновить текст сообщения")
    public String updateMessage(
            @ShellOption(value = {"--id"}) Long id,
            @ShellOption(value = {"--content"}) String content) {
        return commandSupport.execute(() -> "Сообщение обновлено: " + format(chatMessageService.update(id, content)));
    }

    @ShellMethod(key = "message-delete", value = "Удалить сообщение")
    public String deleteMessage(@ShellOption(value = {"--id"}) Long id) {
        return commandSupport.execute(() -> {
            chatMessageService.delete(id);
            return "Сообщение удалено: id=" + id;
        });
    }

    private String format(ChatMessage message) {
        return "id=" + message.id() +
                ", chatId=" + message.chatId() +
                ", authorId=" + message.authorId() +
                ", authorName=" + message.authorName() +
                ", content=" + message.content() +
                ", createdAt=" + message.createdAt();
    }
}
