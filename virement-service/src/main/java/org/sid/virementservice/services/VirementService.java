package org.sid.virementservice.services;

import org.sid.virementservice.dto.VirementRequest;
import org.sid.virementservice.entities.Virement;
import org.sid.virementservice.enums.VirementType;

import java.time.LocalDate;
import java.util.List;

public interface VirementService {
    List<Virement> findAll();

    Virement findById(Long id);

    List<Virement> findByBeneficiaire(Long beneficiaireId);

    List<Virement> findByType(VirementType type);

    List<Virement> findBetween(LocalDate start, LocalDate end);

    Virement create(VirementRequest request);

    Virement update(Long id, VirementRequest request);

    void delete(Long id);
}
