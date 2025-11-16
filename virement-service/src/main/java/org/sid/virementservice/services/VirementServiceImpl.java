package org.sid.virementservice.services;

import org.sid.virementservice.dto.VirementRequest;
import org.sid.virementservice.entities.Virement;
import org.sid.virementservice.enums.VirementType;
import org.sid.virementservice.exceptions.VirementNotFoundException;
import org.sid.virementservice.repositories.VirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class VirementServiceImpl implements VirementService {

    private final VirementRepository repository;

    public VirementServiceImpl(VirementRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Virement> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Virement findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new VirementNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Virement> findByBeneficiaire(Long beneficiaireId) {
        return repository.findByBeneficiaireId(beneficiaireId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Virement> findByType(VirementType type) {
        return repository.findByType(type);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Virement> findBetween(LocalDate start, LocalDate end) {
        LocalDateTime startDate = start.atStartOfDay();
        LocalDateTime endDate = end.atTime(LocalTime.MAX);
        return repository.findByDateVirementBetween(startDate, endDate);
    }

    @Override
    public Virement create(VirementRequest request) {
        Virement virement = mapToEntity(new Virement(), request);
        return repository.save(virement);
    }

    @Override
    public Virement update(Long id, VirementRequest request) {
        Virement existing = findById(id);
        return repository.save(mapToEntity(existing, request));
    }

    @Override
    public void delete(Long id) {
        Virement existing = findById(id);
        repository.delete(existing);
    }

    private Virement mapToEntity(Virement target, VirementRequest request) {
        target.setBeneficiaireId(request.beneficiaireId());
        target.setSourceRib(request.sourceRib());
        target.setMontant(request.montant());
        target.setDescription(request.description());
        target.setType(request.type());
        LocalDateTime date = request.dateVirement() != null ? request.dateVirement() : LocalDateTime.now();
        target.setDateVirement(date);
        return target;
    }
}
