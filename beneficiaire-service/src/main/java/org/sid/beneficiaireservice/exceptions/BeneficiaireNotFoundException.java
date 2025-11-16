package org.sid.beneficiaireservice.exceptions;

public class BeneficiaireNotFoundException extends RuntimeException {
    public BeneficiaireNotFoundException(Long id) {
        super("Bénéficiaire introuvable pour l'identifiant " + id);
    }
}
