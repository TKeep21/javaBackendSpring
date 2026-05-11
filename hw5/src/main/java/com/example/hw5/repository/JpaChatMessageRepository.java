package com.example.hw5.repository;

import com.example.hw5.domain.ChatMessage;
import com.example.hw5.entity.ChatEntity;
import com.example.hw5.entity.ChatMessageEntity;
import com.example.hw5.entity.ContactEntity;
import com.example.hw5.exception.RepositoryException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaChatMessageRepository implements ChatMessageRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public ChatMessage create(ChatMessage message) {
        try {
            ChatMessageEntity entity = new ChatMessageEntity();
            entity.setChat(entityManager.getReference(ChatEntity.class, message.chatId()));
            entity.setAuthor(entityManager.getReference(ContactEntity.class, message.authorId()));
            entity.setContent(message.content());
            entity.setCreatedAt(message.createdAt() == null ? LocalDateTime.now() : message.createdAt());
            entityManager.persist(entity);
            entityManager.flush();
            return findById(entity.getId()).orElseThrow();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось создать сообщение", e);
        }
    }

    @Override
    public Optional<ChatMessage> findById(Long id) {
        try {
            List<ChatMessage> items = entityManager.createQuery(
                            "select new com.example.hw5.domain.ChatMessage(m.id, ch.id, a.id, a.name, m.content, m.createdAt) " +
                                    "from ChatMessageEntity m " +
                                    "join m.chat ch " +
                                    "join m.author a " +
                                    "where m.id = :id",
                            ChatMessage.class)
                    .setParameter("id", id)
                    .getResultList();
            return items.stream().findFirst();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить сообщение", e);
        }
    }

    @Override
    public List<ChatMessage> findByChatId(Long chatId) {
        try {
            return entityManager.createQuery(
                            "select new com.example.hw5.domain.ChatMessage(m.id, ch.id, a.id, a.name, m.content, m.createdAt) " +
                                    "from ChatMessageEntity m " +
                                    "join m.chat ch " +
                                    "join m.author a " +
                                    "where ch.id = :chatId " +
                                    "order by m.createdAt, m.id",
                            ChatMessage.class)
                    .setParameter("chatId", chatId)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить сообщения чата", e);
        }
    }

    @Override
    public ChatMessage update(ChatMessage message) {
        try {
            ChatMessageEntity entity = entityManager.find(ChatMessageEntity.class, message.id());
            if (entity == null) {
                return null;
            }
            entity.setContent(message.content());
            entityManager.flush();
            return findById(entity.getId()).orElseThrow();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось обновить сообщение", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            ChatMessageEntity entity = entityManager.find(ChatMessageEntity.class, id);
            if (entity != null) {
                entityManager.remove(entity);
                entityManager.flush();
            }
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось удалить сообщение", e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        try {
            Long count = entityManager.createQuery("select count(m) from ChatMessageEntity m where m.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось проверить существование сообщения", e);
        }
    }

    @Override
    public long countByAuthorId(Long authorId) {
        try {
            Long count = entityManager.createQuery("select count(m) from ChatMessageEntity m where m.author.id = :authorId", Long.class)
                    .setParameter("authorId", authorId)
                    .getSingleResult();
            return count == null ? 0 : count;
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить число сообщений автора", e);
        }
    }
}
