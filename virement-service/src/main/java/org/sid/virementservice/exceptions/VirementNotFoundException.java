package org.sid.virementservice.exceptions;

public class VirementNotFoundException extends RuntimeException {
    public VirementNotFoundException(Long id) {
        super("Virement introuvable pour l'identifiant " + id);
    }
}
