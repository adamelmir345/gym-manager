package com.gymmanager.exception;

/**
 * Levée lorsqu'un membre demandé n'existe pas en base de données.
 */
public class MembreIntrouvableException extends GymException {

    public MembreIntrouvableException(int id) {
        super("Aucun membre trouvé avec l'identifiant #" + id + ".");
    }

    public MembreIntrouvableException(String message) {
        super(message);
    }
}
