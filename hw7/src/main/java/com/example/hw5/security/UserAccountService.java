package com.example.hw5.security;

import com.example.hw5.domain.AppUser;
import com.example.hw5.entity.ContactEntity;
import com.example.hw5.entity.UserEntity;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.repository.ContactRepository;
import com.example.hw5.repository.UserRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserAccountService {

    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final UserRepository userRepository;
    private final ContactRepository contactRepository;
    private final DatabaseClient databaseClient;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(UserRepository userRepository,
                              ContactRepository contactRepository,
                              DatabaseClient databaseClient,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
        this.databaseClient = databaseClient;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Mono<ContactEntity> register(String username, String password, String name, String email, String phone) {
        return createUserWithContact(username, password, name, email, phone, Set.of(ROLE_USER));
    }

    @Transactional
    public Mono<ContactEntity> createUserWithContact(String username,
                                                     String password,
                                                     String name,
                                                     String email,
                                                     String phone,
                                                     Set<String> roles) {
        return Mono.defer(() -> {
            validateText(username, "Логин");
            validateText(password, "Пароль");
            validateText(name, "Имя контакта");
            validateText(email, "Email");
            validateText(phone, "Телефон");
            Set<String> normalizedRoles = normalizeRoles(roles);
            String normalizedUsername = username.trim();
            return userRepository.existsByUsername(normalizedUsername)
                    .flatMap(exists -> exists
                            ? Mono.error(new ValidationException("Пользователь с таким логином уже существует"))
                            : saveUser(normalizedUsername, password.trim(), normalizedRoles))
                    .flatMap(user -> {
                        ContactEntity contact = new ContactEntity();
                        contact.setName(name.trim());
                        contact.setEmail(email.trim());
                        contact.setPhone(phone.trim());
                        contact.setUserId(user.getId());
                        return contactRepository.save(contact);
                    });
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при создании пользователя", e));
    }

    @Transactional
    public Mono<ContactEntity> updateUserAndContact(ContactEntity contact,
                                                    String username,
                                                    String password,
                                                    Set<String> roles) {
        return Mono.defer(() -> {
            validateText(username, "Логин");
            Set<String> normalizedRoles = normalizeRoles(roles);
            return userRepository.findById(contact.getUserId())
                    .switchIfEmpty(Mono.error(new NotFoundException("Пользователь контакта не найден")))
                    .flatMap(user -> {
                        user.setUsername(username.trim());
                        if (password != null && !password.trim().isEmpty()) {
                            user.setPasswordHash(passwordEncoder.encode(password.trim()));
                        }
                        return userRepository.save(user)
                                .flatMap(saved -> replaceRoles(saved.getId(), normalizedRoles).thenReturn(saved));
                    })
                    .then(contactRepository.save(contact));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при обновлении пользователя", e));
    }

    public Mono<AppUser> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new NotFoundException("Пользователь не найден")))
                .flatMap(this::toAppUser)
                .onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении пользователя", e));
    }

    public Mono<AppUser> findById(Long id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Пользователь не найден")))
                .flatMap(this::toAppUser)
                .onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении пользователя", e));
    }

    @Transactional
    public Mono<Void> deleteUser(Long id) {
        return userRepository.deleteById(id)
                .onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при удалении пользователя", e));
    }

    private Mono<UserEntity> saveUser(String username, String password, Set<String> roles) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setEnabled(true);
        return userRepository.save(user)
                .flatMap(saved -> replaceRoles(saved.getId(), roles).thenReturn(saved));
    }

    private Mono<Void> replaceRoles(Long userId, Set<String> roles) {
        return databaseClient.sql("delete from user_roles where user_id = :userId")
                .bind("userId", userId)
                .fetch()
                .rowsUpdated()
                .thenMany(Flux.fromIterable(roles)
                        .flatMap(role -> databaseClient.sql("""
                                        insert into user_roles(user_id, role)
                                        values (:userId, :role)
                                        """)
                                .bind("userId", userId)
                                .bind("role", role)
                                .fetch()
                                .rowsUpdated()))
                .then();
    }

    private Mono<AppUser> toAppUser(UserEntity user) {
        return findRoles(user.getId())
                .collectList()
                .zipWith(findContactId(user.getId()).defaultIfEmpty(0L))
                .map(tuple -> new AppUser(
                        user.getId(),
                        user.getUsername(),
                        user.getPasswordHash(),
                        user.isEnabled(),
                        tuple.getT2() == 0L ? null : tuple.getT2(),
                        new LinkedHashSet<>(tuple.getT1())
                ));
    }

    public Flux<String> findRoles(Long userId) {
        return databaseClient.sql("""
                        select role
                        from user_roles
                        where user_id = :userId
                        order by role
                        """)
                .bind("userId", userId)
                .map((row, metadata) -> row.get("role", String.class))
                .all();
    }

    private Mono<Long> findContactId(Long userId) {
        return databaseClient.sql("""
                        select id
                        from contacts
                        where user_id = :userId
                        """)
                .bind("userId", userId)
                .map((row, metadata) -> row.get("id", Long.class))
                .one();
    }

    public static Set<String> normalizeRoles(Set<String> roles) {
        Set<String> normalized = new LinkedHashSet<>();
        if (roles != null) {
            for (String role : roles) {
                if (role == null || role.trim().isEmpty()) {
                    continue;
                }
                String value = role.trim().toUpperCase();
                if (!value.startsWith("ROLE_")) {
                    value = "ROLE_" + value;
                }
                if (List.of(ROLE_USER, ROLE_ADMIN).contains(value)) {
                    normalized.add(value);
                }
            }
        }
        normalized.add(ROLE_USER);
        return normalized;
    }

    private void validateText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " не должен быть пустым");
        }
    }
}
