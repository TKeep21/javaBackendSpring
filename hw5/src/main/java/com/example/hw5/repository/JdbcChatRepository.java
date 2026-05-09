package com.example.hw5.repository;

import com.example.hw5.domain.Chat;
import com.example.hw5.domain.ChatDetails;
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
public class JdbcChatRepository implements ChatRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Chat> chatRowMapper = (rs, rowNum) -> new Chat(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getLong("owner_id")
    );

    private final RowMapper<ChatDetails> detailsRowMapper = (rs, rowNum) -> new ChatDetails(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getLong("owner_id"),
            rs.getString("owner_name"),
            rs.getInt("participants_count")
    );

    public JdbcChatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Chat create(Chat chat) {
        try {
            String sql = "insert into chats(title, description, owner_id) values (?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, chat.title());
                statement.setString(2, chat.description());
                statement.setLong(3, chat.ownerId());
                return statement;
            }, keyHolder);
            Long id = Objects.requireNonNull(keyHolder.getKey()).longValue();
            return new Chat(id, chat.title(), chat.description(), chat.ownerId());
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось создать чат", e);
        }
    }

    @Override
    public Optional<Chat> findById(Long id) {
        try {
            String sql = "select id, title, description, owner_id from chats where id = ?";
            List<Chat> chats = jdbcTemplate.query(sql, chatRowMapper, id);
            return chats.stream().findFirst();
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось получить чат", e);
        }
    }

    @Override
    public Optional<ChatDetails> findDetailedById(Long id) {
        try {
            String sql = """
                    select ch.id,
                           ch.title,
                           ch.description,
                           ch.owner_id,
                           c.name as owner_name,
                           coalesce((select count(*) from chat_participants p where p.chat_id = ch.id), 0) as participants_count
                    from chats ch
                    join contacts c on c.id = ch.owner_id
                    where ch.id = ?
                    """;
            List<ChatDetails> chats = jdbcTemplate.query(sql, detailsRowMapper, id);
            return chats.stream().findFirst();
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось получить данные чата", e);
        }
    }

    @Override
    public List<ChatDetails> findAllDetailed() {
        try {
            String sql = """
                    select ch.id,
                           ch.title,
                           ch.description,
                           ch.owner_id,
                           c.name as owner_name,
                           coalesce((select count(*) from chat_participants p where p.chat_id = ch.id), 0) as participants_count
                    from chats ch
                    join contacts c on c.id = ch.owner_id
                    order by ch.id
                    """;
            return jdbcTemplate.query(sql, detailsRowMapper);
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось получить список чатов", e);
        }
    }

    @Override
    public int update(Chat chat) {
        try {
            String sql = "update chats set title = ?, description = ?, owner_id = ? where id = ?";
            return jdbcTemplate.update(sql, chat.title(), chat.description(), chat.ownerId(), chat.id());
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось обновить чат", e);
        }
    }

    @Override
    public int deleteById(Long id) {
        try {
            String sql = "delete from chats where id = ?";
            return jdbcTemplate.update(sql, id);
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось удалить чат", e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        try {
            String sql = "select count(*) from chats where id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось проверить существование чата", e);
        }
    }

    @Override
    public int countByOwnerId(Long ownerId) {
        try {
            String sql = "select count(*) from chats where owner_id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, ownerId);
            return count == null ? 0 : count;
        } catch (DataAccessException e) {
            throw new RepositoryException("Не удалось получить число чатов владельца", e);
        }
    }
}
