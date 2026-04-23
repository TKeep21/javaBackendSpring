package app.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import app.user.User;

@Component
public class UserConverter implements Converter<String, User> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public User convert(String source) {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("User setting is empty");
        }

        User user;
        try {
            user = objectMapper.readValue(source.trim(), User.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to parse User JSON", e);
        }
        validate(user);
        return user;
    }

    private void validate(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User object is null");
        }

        if (user.getName() == null || user.getName().isBlank()) {
            throw new IllegalArgumentException("User name cannot be empty");
        }

        if (user.getForm() == null) {
            throw new IllegalArgumentException("Form is required");
        }
    }
}
