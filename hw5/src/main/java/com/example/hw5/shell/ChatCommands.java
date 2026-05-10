package com.example.hw5.shell;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.service.ChatService;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.util.List;

@ShellComponent
public class ChatCommands {

    private final ChatService chatService;
    private final CommandSupport commandSupport;

    public ChatCommands(ChatService chatService, CommandSupport commandSupport) {
        this.chatService = chatService;
        this.commandSupport = commandSupport;
    }

    @ShellMethod(key = "chat-create", value = "Создать чат")
    public String createChat(
            @ShellOption(value = {"--title"}) String title,
            @ShellOption(value = {"--description"}, defaultValue = ShellOption.NULL) String description,
            @ShellOption(value = {"--owner-id", "--ownerId"}) Long ownerId) {
        return commandSupport.execute(() -> {
            ChatDetails chat = chatService.create(title, description, ownerId);
            return "Создан чат: " + format(chat);
        });
    }

    @ShellMethod(key = "chat-get", value = "Получить чат по id")
    public String getChat(@ShellOption(value = {"--id"}) Long id) {
        return commandSupport.execute(() -> "Чат: " + format(chatService.getById(id)));
    }

    @ShellMethod(key = "chat-list", value = "Список чатов")
    public String listChats() {
        return commandSupport.execute(() -> {
            List<ChatDetails> chats = chatService.getAll();
            if (chats.isEmpty()) {
                return "Чаты не найдены";
            }
            return chats.stream().map(this::format).reduce((a, b) -> a + System.lineSeparator() + b).orElse("Чаты не найдены");
        });
    }

    @ShellMethod(key = "chat-update", value = "Обновить чат")
    public String updateChat(
            @ShellOption(value = {"--id"}) Long id,
            @ShellOption(value = {"--title"}) String title,
            @ShellOption(value = {"--description"}, defaultValue = ShellOption.NULL) String description,
            @ShellOption(value = {"--owner-id", "--ownerId"}) Long ownerId) {
        return commandSupport.execute(() -> {
            ChatDetails chat = chatService.update(id, title, description, ownerId);
            return "Чат обновлен: " + format(chat);
        });
    }

    @ShellMethod(key = "chat-delete", value = "Удалить чат")
    public String deleteChat(@ShellOption(value = {"--id"}) Long id) {
        return commandSupport.execute(() -> {
            chatService.delete(id);
            return "Чат удален: id=" + id;
        });
    }

    private String format(ChatDetails chat) {
        return "id=" + chat.id() +
                ", title=" + chat.title() +
                ", description=" + (chat.description() == null ? "-" : chat.description()) +
                ", ownerId=" + chat.ownerId() +
                ", ownerName=" + chat.ownerName() +
                ", participants=" + chat.participantsCount();
    }
}
