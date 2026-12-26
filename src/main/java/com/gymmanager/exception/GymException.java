package com.gymmanager.exception;

/**
 * Exception racine de toutes les erreurs métier de GymManager.
 */
public class GymException extends RuntimeException {

    public GymException(String message) {
        super(message);
    }

    public GymException(String message, Throwable cause) {
        super(message, cause);
    }
}
