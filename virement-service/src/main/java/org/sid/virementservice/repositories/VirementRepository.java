package org.sid.virementservice.repositories;

import org.sid.virementservice.entities.Virement;
import org.sid.virementservice.enums.VirementType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VirementRepository extends JpaRepository<Virement, Long> {
    List<Virement> findByBeneficiaireId(Long beneficiaireId);

    List<Virement> findByType(VirementType type);

    List<Virement> findByDateVirementBetween(LocalDateTime start, LocalDateTime end);
}
