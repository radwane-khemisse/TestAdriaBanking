package org.sid.beneficiaireservice.services;

import org.sid.beneficiaireservice.dto.BeneficiaireRequest;
import org.sid.beneficiaireservice.entities.Beneficiaire;
import org.sid.beneficiaireservice.enums.BeneficiaireType;
import org.sid.beneficiaireservice.exceptions.BeneficiaireNotFoundException;
import org.sid.beneficiaireservice.repositories.BeneficiaireRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BeneficiaireServiceImpl implements BeneficiaireService {

    private final BeneficiaireRepository repository;

    public BeneficiaireServiceImpl(BeneficiaireRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Beneficiaire> findAll(Optional<BeneficiaireType> type) {
        return type.map(repository::findByTypeOrderByNomAsc)
                .orElseGet(() -> repository.findAll().stream()
                        .sorted((b1, b2) -> b1.getNom().compareToIgnoreCase(b2.getNom()))
                        .toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Beneficiaire findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BeneficiaireNotFoundException(id));
    }

    @Override
    public Beneficiaire create(BeneficiaireRequest request) {
        Beneficiaire beneficiaire = mapToEntity(request);
        return repository.save(beneficiaire);
    }

    @Override
    public Beneficiaire update(Long id, BeneficiaireRequest request) {
        Beneficiaire existing = findById(id);
        existing.setNom(request.nom());
        existing.setPrenom(request.prenom());
        existing.setRib(request.rib());
        existing.setType(request.type());
        return repository.save(existing);
    }

    @Override
    public void delete(Long id) {
        Beneficiaire existing = findById(id);
        repository.delete(existing);
    }

    private Beneficiaire mapToEntity(BeneficiaireRequest request) {
        Beneficiaire beneficiaire = new Beneficiaire();
        beneficiaire.setNom(request.nom());
        beneficiaire.setPrenom(request.prenom());
        beneficiaire.setRib(request.rib());
        beneficiaire.setType(request.type());
        return beneficiaire;
    }
}
