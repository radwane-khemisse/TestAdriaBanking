package org.sid.beneficiaireservice.web;

import jakarta.validation.Valid;
import org.sid.beneficiaireservice.dto.BeneficiaireRequest;
import org.sid.beneficiaireservice.entities.Beneficiaire;
import org.sid.beneficiaireservice.enums.BeneficiaireType;
import org.sid.beneficiaireservice.services.BeneficiaireService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/beneficiaires")
@Validated
public class BeneficiaireController {

    private final BeneficiaireService beneficiaireService;

    public BeneficiaireController(BeneficiaireService beneficiaireService) {
        this.beneficiaireService = beneficiaireService;
    }

    @GetMapping
    public List<Beneficiaire> getAll(@RequestParam(value = "type", required = false) BeneficiaireType type) {
        return beneficiaireService.findAll(Optional.ofNullable(type));
    }

    @GetMapping("/{id}")
    public Beneficiaire getById(@PathVariable Long id) {
        return beneficiaireService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Beneficiaire> create(@RequestBody @Valid BeneficiaireRequest request) {
        Beneficiaire saved = beneficiaireService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public Beneficiaire update(@PathVariable Long id, @RequestBody @Valid BeneficiaireRequest request) {
        return beneficiaireService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        beneficiaireService.delete(id);
    }
}
