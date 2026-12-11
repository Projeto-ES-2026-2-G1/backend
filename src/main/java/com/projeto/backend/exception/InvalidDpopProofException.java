package com.projeto.backend.exception;

public class InvalidDpopProofException extends RuntimeException {

    private final String reason;

    public InvalidDpopProofException(String reason) {
        super("Invalid DPoP proof");
        this.reason = reason;
    }

    public InvalidDpopProofException(String reason, Throwable cause) {
        super("Invalid DPoP proof", cause);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
