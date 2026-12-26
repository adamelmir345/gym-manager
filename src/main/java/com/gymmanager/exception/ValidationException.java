package com.gymmanager.exception;

/**
 * Levée lorsqu'une saisie ou une donnée ne respecte pas les règles de validation.
 */
public class ValidationException extends GymException {

    public ValidationException(String message) {
        super(message);
    }
}
