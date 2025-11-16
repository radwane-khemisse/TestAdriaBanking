package org.sid.virementservice;

import org.junit.jupiter.api.Test;
import org.sid.virementservice.entities.Virement;
import org.sid.virementservice.enums.VirementType;
import org.sid.virementservice.repositories.VirementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class VirementServiceApplicationTests {

    @Autowired
    private VirementRepository repository;

    @Test
    void shouldPersistVirement() {
        Virement virement = new Virement(null, 5L, "RIB0000000000000001",
                new BigDecimal("99.99"), "Test persistence",
                LocalDateTime.now(), VirementType.NORMAL);

        Virement saved = repository.save(virement);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent();
    }
}
