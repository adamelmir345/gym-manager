package com.gymmanager.exception;

/**
 * Levée lorsqu'une opération sur un abonnement est impossible ou invalide.
 */
public class AbonnementInvalideException extends GymException {

    public AbonnementInvalideException(String message) {
        super(message);
    }
}
