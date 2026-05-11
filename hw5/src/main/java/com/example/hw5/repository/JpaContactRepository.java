package com.example.hw5.repository;

import com.example.hw5.domain.Contact;
import com.example.hw5.entity.ContactEntity;
import com.example.hw5.exception.RepositoryException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaContactRepository implements ContactRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Contact create(Contact contact) {
        try {
            ContactEntity entity = new ContactEntity();
            entity.setName(contact.name());
            entity.setEmail(contact.email());
            entity.setPhone(contact.phone());
            entityManager.persist(entity);
            entityManager.flush();
            return map(entity);
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось создать контакт", e);
        }
    }

    @Override
    public Optional<Contact> findById(Long id) {
        try {
            ContactEntity entity = entityManager.find(ContactEntity.class, id);
            return Optional.ofNullable(entity).map(this::map);
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить контакт", e);
        }
    }

    @Override
    public List<Contact> findAll() {
        try {
            return entityManager.createQuery("select c from ContactEntity c order by c.id", ContactEntity.class)
                    .getResultList()
                    .stream()
                    .map(this::map)
                    .toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось получить список контактов", e);
        }
    }

    @Override
    public Contact update(Contact contact) {
        try {
            ContactEntity entity = entityManager.find(ContactEntity.class, contact.id());
            if (entity == null) {
                return null;
            }
            entity.setName(contact.name());
            entity.setEmail(contact.email());
            entity.setPhone(contact.phone());
            entityManager.flush();
            return map(entity);
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось обновить контакт", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            ContactEntity entity = entityManager.find(ContactEntity.class, id);
            if (entity != null) {
                entityManager.remove(entity);
                entityManager.flush();
            }
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось удалить контакт", e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        try {
            Long count = entityManager.createQuery("select count(c) from ContactEntity c where c.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (RuntimeException e) {
            throw new RepositoryException("Не удалось проверить существование контакта", e);
        }
    }

    private Contact map(ContactEntity entity) {
        return new Contact(entity.getId(), entity.getName(), entity.getEmail(), entity.getPhone());
    }
}
