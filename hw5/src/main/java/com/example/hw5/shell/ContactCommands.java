package com.example.hw5.shell;

import com.example.hw5.domain.Contact;
import com.example.hw5.service.ContactService;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.util.List;

@ShellComponent
public class ContactCommands {

    private final ContactService contactService;
    private final CommandSupport commandSupport;

    public ContactCommands(ContactService contactService, CommandSupport commandSupport) {
        this.contactService = contactService;
        this.commandSupport = commandSupport;
    }

    @ShellMethod(key = "contact-create", value = "Создать контакт")
    public String createContact(@ShellOption String name,
                                @ShellOption String email,
                                @ShellOption String phone) {
        return commandSupport.execute(() -> {
            Contact contact = contactService.create(name, email, phone);
            return "Создан контакт: " + format(contact);
        });
    }

    @ShellMethod(key = "contact-get", value = "Получить контакт по id")
    public String getContact(@ShellOption Long id) {
        return commandSupport.execute(() -> "Контакт: " + format(contactService.getById(id)));
    }

    @ShellMethod(key = "contact-list", value = "Список контактов")
    public String listContacts() {
        return commandSupport.execute(() -> {
            List<Contact> contacts = contactService.getAll();
            if (contacts.isEmpty()) {
                return "Контакты не найдены";
            }
            return contacts.stream().map(this::format).reduce((a, b) -> a + System.lineSeparator() + b).orElse("Контакты не найдены");
        });
    }

    @ShellMethod(key = "contact-update", value = "Обновить контакт")
    public String updateContact(@ShellOption Long id,
                                @ShellOption String name,
                                @ShellOption String email,
                                @ShellOption String phone) {
        return commandSupport.execute(() -> {
            Contact contact = contactService.update(id, name, email, phone);
            return "Контакт обновлен: " + format(contact);
        });
    }

    @ShellMethod(key = "contact-delete", value = "Удалить контакт")
    public String deleteContact(@ShellOption Long id) {
        return commandSupport.execute(() -> {
            contactService.delete(id);
            return "Контакт удален: id=" + id;
        });
    }

    private String format(Contact contact) {
        return "id=" + contact.id() + ", name=" + contact.name() + ", email=" + contact.email() + ", phone=" + contact.phone();
    }
}
