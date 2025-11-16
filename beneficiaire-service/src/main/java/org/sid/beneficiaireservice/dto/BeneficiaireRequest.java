package org.sid.beneficiaireservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.sid.beneficiaireservice.enums.BeneficiaireType;

public record BeneficiaireRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 50, message = "Le nom ne doit pas dépasser 50 caractères")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 50, message = "Le prénom ne doit pas dépasser 50 caractères")
        String prenom,

        @NotBlank(message = "Le RIB est obligatoire")
        @Size(min = 10, max = 34, message = "Le RIB doit contenir entre 10 et 34 caractères")
        String rib,

        @NotNull(message = "Le type est obligatoire")
        BeneficiaireType type
) {
}
