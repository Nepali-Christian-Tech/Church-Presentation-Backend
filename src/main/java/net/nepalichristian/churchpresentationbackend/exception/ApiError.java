package net.nepalichristian.churchpresentationbackend.exception;

/**
 * JSON body returned for every error response: {@code {status, error, message}}.
 */
public record ApiError(int status, String error, String message) {
}
