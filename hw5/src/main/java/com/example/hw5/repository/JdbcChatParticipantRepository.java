package com.example.hw5.repository;

import com.example.hw5.domain.Contact;
import com.example.hw5.exception.RepositoryException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcChatParticipantRepository implements ChatParticipantRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Contact> participantRowMapper = (rs, rowNum) -> new Contact(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone")
    );

    public JdbcChatParticipantRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean exists(Long chatId, Long contactId) {
        try {
            String sql = "select count(*) from chat_participants where chat_id = ? and contact_id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, chatId, contactId);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось проверить участника чата", e);
        }
    }

    @Override
    public int add(Long chatId, Long contactId) {
        try {
            String sql = "insert into chat_participants(chat_id, contact_id) values (?, ?)";
            return jdbcTemplate.update(sql, chatId, contactId);
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось добавить участника чата", e);
        }
    }

    @Override
    public int remove(Long chatId, Long contactId) {
        try {
            String sql = "delete from chat_participants where chat_id = ? and contact_id = ?";
            return jdbcTemplate.update(sql, chatId, contactId);
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось удалить участника чата", e);
        }
    }

    @Override
    public int removeByChatId(Long chatId) {
        try {
            String sql = "delete from chat_participants where chat_id = ?";
            return jdbcTemplate.update(sql, chatId);
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось удалить участников чата", e);
        }
    }

    @Override
    public List<Contact> findParticipantsByChatId(Long chatId) {
        try {
            String sql = """
                    select c.id, c.name, c.email, c.phone
                    from chat_participants p
                    join contacts c on c.id = p.contact_id
                    where p.chat_id = ?
                    order by c.id
                    """;
            return jdbcTemplate.query(sql, participantRowMapper, chatId);
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось получить список участников", e);
        }
    }
}
