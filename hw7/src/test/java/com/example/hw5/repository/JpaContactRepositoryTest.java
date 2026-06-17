package com.example.hw5.repository;

import com.example.hw5.entity.ContactEntity;
import com.example.hw5.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@DataR2dbcTest(properties = {
        "spring.sql.init.mode=always",
        "spring.r2dbc.url=r2dbc:h2:mem:///contact-repository-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class JpaContactRepositoryTest {

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveAndFindById() {
        UserEntity user = new UserEntity();
        user.setUsername("diana");
        user.setPasswordHash("$2a$10$hashhashhashhashhashhashhashhashhashhashhashhashhashha");
        user.setEnabled(true);

        StepVerifier.create(userRepository.save(user)
                        .flatMap(savedUser -> {
                            ContactEntity entity = new ContactEntity();
                            entity.setName("Diana");
                            entity.setEmail("diana@example.com");
                            entity.setPhone("+70000000004");
                            entity.setUserId(savedUser.getId());
                            return contactRepository.save(entity);
                        })
                        .flatMap(saved -> contactRepository.findById(saved.getId())))
                .assertNext(reloaded -> {
                    assertThat(reloaded.getName()).isEqualTo("Diana");
                    assertThat(reloaded.getEmail()).isEqualTo("diana@example.com");
                })
                .verifyComplete();
    }

    @Test
    void updateExistingContact() {
        StepVerifier.create(contactRepository.findById(1L)
                        .flatMap(entity -> {
                            entity.setName("Alice Updated");
                            entity.setEmail("alice.updated@example.com");
                            entity.setPhone("+70000000011");
                            return contactRepository.save(entity);
                        })
                        .flatMap(saved -> contactRepository.findById(saved.getId())))
                .assertNext(reloaded -> {
                    assertThat(reloaded.getName()).isEqualTo("Alice Updated");
                    assertThat(reloaded.getEmail()).isEqualTo("alice.updated@example.com");
                })
                .verifyComplete();
    }
}
