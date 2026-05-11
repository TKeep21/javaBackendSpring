package com.example.hw5.shell;

import com.example.hw5.domain.Contact;
import com.example.hw5.service.ChatParticipantService;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.util.List;

@ShellComponent
public class ChatParticipantCommands {

    private final ChatParticipantService chatParticipantService;
    private final CommandSupport commandSupport;

    public ChatParticipantCommands(ChatParticipantService chatParticipantService, CommandSupport commandSupport) {
        this.chatParticipantService = chatParticipantService;
        this.commandSupport = commandSupport;
    }

    @ShellMethod(key = "chat-member-add", value = "Добавить участника в чат")
    public String addParticipant(
            @ShellOption(value = {"--chat-id", "--chatId"}) Long chatId,
            @ShellOption(value = {"--contact-id", "--contactId"}) Long contactId) {
        return commandSupport.execute(() -> {
            chatParticipantService.addParticipant(chatId, contactId);
            return "Участник добавлен: chatId=" + chatId + ", contactId=" + contactId;
        });
    }

    @ShellMethod(key = "chat-member-remove", value = "Удалить участника из чата")
    public String removeParticipant(
            @ShellOption(value = {"--chat-id", "--chatId"}) Long chatId,
            @ShellOption(value = {"--contact-id", "--contactId"}) Long contactId) {
        return commandSupport.execute(() -> {
            chatParticipantService.removeParticipant(chatId, contactId);
            return "Участник удален: chatId=" + chatId + ", contactId=" + contactId;
        });
    }

    @ShellMethod(key = "chat-member-list", value = "Список участников чата")
    public String listParticipants(@ShellOption(value = {"--chat-id", "--chatId"}) Long chatId) {
        return commandSupport.execute(() -> {
            List<Contact> participants = chatParticipantService.listParticipants(chatId);
            if (participants.isEmpty()) {
                return "В чате нет участников";
            }
            return participants.stream().map(this::format).reduce((a, b) -> a + System.lineSeparator() + b).orElse("В чате нет участников");
        });
    }

    private String format(Contact contact) {
        return "id=" + contact.id() + ", name=" + contact.name() + ", email=" + contact.email() + ", phone=" + contact.phone();
    }
}
