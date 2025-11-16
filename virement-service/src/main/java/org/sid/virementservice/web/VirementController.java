package org.sid.virementservice.web;

import jakarta.validation.Valid;
import org.sid.virementservice.dto.VirementRequest;
import org.sid.virementservice.entities.Virement;
import org.sid.virementservice.enums.VirementType;
import org.sid.virementservice.services.VirementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/virements")
public class VirementController {

    private final VirementService virementService;

    public VirementController(VirementService virementService) {
        this.virementService = virementService;
    }

    @GetMapping
    public List<Virement> getAll(@RequestParam(value = "beneficiaireId", required = false) Long beneficiaireId,
                                 @RequestParam(value = "type", required = false) VirementType type,
                                 @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                 @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (beneficiaireId != null) {
            return virementService.findByBeneficiaire(beneficiaireId);
        }
        if (type != null) {
            return virementService.findByType(type);
        }
        if (startDate != null && endDate != null) {
            return virementService.findBetween(startDate, endDate);
        }
        return virementService.findAll();
    }

    @GetMapping("/{id}")
    public Virement getById(@PathVariable Long id) {
        return virementService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Virement> create(@Valid @RequestBody VirementRequest request) {
        Virement saved = virementService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public Virement update(@PathVariable Long id, @Valid @RequestBody VirementRequest request) {
        return virementService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        virementService.delete(id);
    }
}
