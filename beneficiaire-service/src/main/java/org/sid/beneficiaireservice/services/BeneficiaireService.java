package org.sid.beneficiaireservice.services;

import org.sid.beneficiaireservice.dto.BeneficiaireRequest;
import org.sid.beneficiaireservice.entities.Beneficiaire;
import org.sid.beneficiaireservice.enums.BeneficiaireType;

import java.util.List;
import java.util.Optional;

public interface BeneficiaireService {
    List<Beneficiaire> findAll(Optional<BeneficiaireType> type);

    Beneficiaire findById(Long id);

    Beneficiaire create(BeneficiaireRequest request);

    Beneficiaire update(Long id, BeneficiaireRequest request);

    void delete(Long id);
}
