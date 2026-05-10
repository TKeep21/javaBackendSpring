package com.example.hw5.repository;

import com.example.hw5.domain.Contact;
import com.example.hw5.entity.ChatEntity;
import com.example.hw5.entity.ContactEntity;
import com.example.hw5.exception.RepositoryException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaChatParticipantRepository implements ChatParticipantRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public boolean exists(Long chatId, Long contactId) {
        try {
            Long count = entityManager.createQuery(
                            "select count(c) from ChatEntity ch join ch.participants c where ch.id = :chatId and c.id = :contactId",
                            Long.class)
                    .setParameter("chatId", chatId)
                    .setParameter("contactId", contactId)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось проверить участника чата", e);
        }
    }

    @Override
    public void add(Long chatId, Long contactId) {
        try {
            ChatEntity chat = entityManager.find(ChatEntity.class, chatId);
            ContactEntity contact = entityManager.getReference(ContactEntity.class, contactId);
            chat.getParticipants().add(contact);
            entityManager.flush();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось добавить участника", e);
        }
    }

    @Override
    public boolean remove(Long chatId, Long contactId) {
        try {
            ChatEntity chat = entityManager.find(ChatEntity.class, chatId);
            boolean removed = chat.getParticipants().removeIf(contact -> contact.getId().equals(contactId));
            entityManager.flush();
            return removed;
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось удалить участника", e);
        }
    }

    @Override
    public int removeByChatId(Long chatId) {
        try {
            ChatEntity chat = entityManager.createQuery(
                            "select ch from ChatEntity ch left join fetch ch.participants where ch.id = :chatId",
                            ChatEntity.class)
                    .setParameter("chatId", chatId)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
            if (chat == null) {
                return 0;
            }
            int size = chat.getParticipants().size();
            chat.getParticipants().clear();
            entityManager.flush();
            return size;
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось удалить участников чата", e);
        }
    }

    @Override
    public List<Contact> findParticipantsByChatId(Long chatId) {
        try {
            return entityManager.createQuery(
                            "select new com.example.hw5.domain.Contact(c.id, c.name, c.email, c.phone) " +
                                    "from ChatEntity ch join ch.participants c " +
                                    "where ch.id = :chatId order by c.id",
                            Contact.class)
                    .setParameter("chatId", chatId)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить список участников", e);
        }
    }
}
