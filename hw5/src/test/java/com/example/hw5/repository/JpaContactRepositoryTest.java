package com.example.hw5.repository;

import com.example.hw5.domain.Contact;
import com.example.hw5.entity.ContactEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=always"
})
@Import(JpaContactRepository.class)
class JpaContactRepositoryTest {

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void createAndFindById() {
        Contact saved = contactRepository.create(new Contact(null, "Diana", "diana@example.com", "+70000000004"));

        ContactEntity entity = testEntityManager.find(ContactEntity.class, saved.id());

        assertThat(entity).isNotNull();
        assertThat(entity.getEmail()).isEqualTo("diana@example.com");
        assertThat(contactRepository.findById(saved.id())).isPresent();
    }

    @Test
    void updateContact() {
        ContactEntity entity = testEntityManager.find(ContactEntity.class, 1L);
        Contact updated = contactRepository.update(new Contact(entity.getId(), "Alice Updated", "alice.updated@example.com", "+70000000011"));

        testEntityManager.clear();
        ContactEntity reloaded = testEntityManager.find(ContactEntity.class, 1L);

        assertThat(updated).isNotNull();
        assertThat(reloaded.getName()).isEqualTo("Alice Updated");
        assertThat(reloaded.getEmail()).isEqualTo("alice.updated@example.com");
    }
}
