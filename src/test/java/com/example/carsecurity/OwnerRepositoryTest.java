package com.example.carsecurity;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.carsecurity.domain.Owner;
import com.example.carsecurity.repository.OwnerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(TestConfig.class)
class OwnerRepositoryTest {

    @Autowired
    private OwnerRepository repository;

    @Test
    void saveOwner() {
        repository.save(new Owner(null, "Lucy"));
        assertThat(repository.findFirstByName("Lucy").isPresent()).isTrue();
    }

    @Test
    void deleteOwners() {
        repository.save(new Owner(null, "Lisa"));
        repository.deleteAll();
        assertThat(repository.count()).isEqualTo(0);
    }
}
