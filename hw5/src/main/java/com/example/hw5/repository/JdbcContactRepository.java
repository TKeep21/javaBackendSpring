package com.example.hw5.repository;

import com.example.hw5.domain.Contact;
import com.example.hw5.exception.RepositoryException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JdbcContactRepository implements ContactRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Contact> contactRowMapper = (rs, rowNum) -> new Contact(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone")
    );

    public JdbcContactRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Contact create(Contact contact) {
        try {
            String sql = "insert into contacts(name, email, phone) values (?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, contact.name());
                statement.setString(2, contact.email());
                statement.setString(3, contact.phone());
                return statement;
            }, keyHolder);
            Long id = Objects.requireNonNull(keyHolder.getKey()).longValue();
            return new Contact(id, contact.name(), contact.email(), contact.phone());
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось создать контакт", e);
        }
    }

    @Override
    public Optional<Contact> findById(Long id) {
        try {
            String sql = "select id, name, email, phone from contacts where id = ?";
            List<Contact> result = jdbcTemplate.query(sql, contactRowMapper, id);
            return result.stream().findFirst();
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось получить контакт", e);
        }
    }

    @Override
    public List<Contact> findAll() {
        try {
            String sql = "select id, name, email, phone from contacts order by id";
            return jdbcTemplate.query(sql, contactRowMapper);
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось получить список контактов", e);
        }
    }

    @Override
    public int update(Contact contact) {
        try {
            String sql = "update contacts set name = ?, email = ?, phone = ? where id = ?";
            return jdbcTemplate.update(sql, contact.name(), contact.email(), contact.phone(), contact.id());
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось обновить контакт", e);
        }
    }

    @Override
    public int deleteById(Long id) {
        try {
            String sql = "delete from contacts where id = ?";
            return jdbcTemplate.update(sql, id);
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось удалить контакт", e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        try {
            String sql = "select count(*) from contacts where id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось проверить существование контакта", e);
        }
    }
}
