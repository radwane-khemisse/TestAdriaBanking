package org.sid.virementservice.dto;

import jakarta.validation.constraints.*;
import org.sid.virementservice.enums.VirementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VirementRequest(
        @NotNull(message = "L'identifiant du bénéficiaire est obligatoire")
        Long beneficiaireId,

        @NotBlank(message = "Le RIB source est obligatoire")
        @Size(min = 10, max = 34, message = "Le RIB doit contenir entre 10 et 34 caractères")
        String sourceRib,

        @NotNull(message = "Le montant est obligatoire")
        @DecimalMin(value = "1.00", inclusive = true, message = "Le montant doit être supérieur ou égal à 1")
        BigDecimal montant,

        @NotBlank(message = "La description est obligatoire")
        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
        String description,

        LocalDateTime dateVirement,

        @NotNull(message = "Le type est obligatoire")
        VirementType type
) {
}
