package com.example.hw5.repository;

import com.example.hw5.domain.Chat;
import com.example.hw5.domain.ChatDetails;
import com.example.hw5.entity.ChatEntity;
import com.example.hw5.entity.ContactEntity;
import com.example.hw5.exception.RepositoryException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaChatRepository implements ChatRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Chat create(Chat chat) {
        try {
            ChatEntity entity = new ChatEntity();
            entity.setTitle(chat.title());
            entity.setDescription(chat.description());
            entity.setOwner(entityManager.getReference(ContactEntity.class, chat.ownerId()));
            entityManager.persist(entity);
            entityManager.flush();
            return map(entity);
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось создать чат", e);
        }
    }

    @Override
    public Optional<Chat> findById(Long id) {
        try {
            ChatEntity entity = entityManager.find(ChatEntity.class, id);
            return Optional.ofNullable(entity).map(this::map);
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить чат", e);
        }
    }

    @Override
    public Optional<ChatDetails> findDetailedById(Long id) {
        try {
            List<ChatDetails> items = entityManager.createQuery(
                            "select new com.example.hw5.domain.ChatDetails(c.id, c.title, c.description, o.id, o.name, count(distinct p.id)) " +
                                    "from ChatEntity c " +
                                    "join c.owner o " +
                                    "left join c.participants p " +
                                    "where c.id = :id " +
                                    "group by c.id, c.title, c.description, o.id, o.name",
                            ChatDetails.class)
                    .setParameter("id", id)
                    .getResultList();
            return items.stream().findFirst();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить данные чата", e);
        }
    }

    @Override
    public List<ChatDetails> findAllDetailed() {
        try {
            return entityManager.createQuery(
                            "select new com.example.hw5.domain.ChatDetails(c.id, c.title, c.description, o.id, o.name, count(distinct p.id)) " +
                                    "from ChatEntity c " +
                                    "join c.owner o " +
                                    "left join c.participants p " +
                                    "group by c.id, c.title, c.description, o.id, o.name " +
                                    "order by c.id",
                            ChatDetails.class)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить список чатов", e);
        }
    }

    @Override
    public Chat update(Chat chat) {
        try {
            ChatEntity entity = entityManager.find(ChatEntity.class, chat.id());
            if (entity == null) {
                return null;
            }
            entity.setTitle(chat.title());
            entity.setDescription(chat.description());
            entity.setOwner(entityManager.getReference(ContactEntity.class, chat.ownerId()));
            entityManager.flush();
            return map(entity);
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось обновить чат", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            ChatEntity entity = entityManager.find(ChatEntity.class, id);
            if (entity != null) {
                entityManager.remove(entity);
                entityManager.flush();
            }
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось удалить чат", e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        try {
            Long count = entityManager.createQuery("select count(c) from ChatEntity c where c.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось проверить существование чата", e);
        }
    }

    @Override
    public long countByOwnerId(Long ownerId) {
        try {
            Long count = entityManager.createQuery("select count(c) from ChatEntity c where c.owner.id = :ownerId", Long.class)
                    .setParameter("ownerId", ownerId)
                    .getSingleResult();
            return count == null ? 0 : count;
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить число чатов владельца", e);
        }
    }

    private Chat map(ChatEntity entity) {
        return new Chat(entity.getId(), entity.getTitle(), entity.getDescription(), entity.getOwner().getId());
    }
}
