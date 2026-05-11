package com.example.hw5.repository;

import com.example.hw5.entity.ContactEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=always"
})
class JpaContactRepositoryTest {

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void saveAndFindById() {
        ContactEntity entity = new ContactEntity();
        entity.setName("Diana");
        entity.setEmail("diana@example.com");
        entity.setPhone("+70000000004");

        ContactEntity saved = contactRepository.save(entity);
        testEntityManager.flush();
        testEntityManager.clear();

        ContactEntity reloaded = contactRepository.findById(saved.getId()).orElseThrow();

        assertThat(reloaded.getName()).isEqualTo("Diana");
        assertThat(reloaded.getEmail()).isEqualTo("diana@example.com");
    }

    @Test
    void updateExistingContact() {
        ContactEntity entity = contactRepository.findById(1L).orElseThrow();
        entity.setName("Alice Updated");
        entity.setEmail("alice.updated@example.com");
        entity.setPhone("+70000000011");
        contactRepository.save(entity);

        testEntityManager.flush();
        testEntityManager.clear();

        ContactEntity reloaded = testEntityManager.find(ContactEntity.class, 1L);

        assertThat(reloaded.getName()).isEqualTo("Alice Updated");
        assertThat(reloaded.getEmail()).isEqualTo("alice.updated@example.com");
    }
}
