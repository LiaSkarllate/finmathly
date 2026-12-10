package dev.liaskarllate.finmathly.registry.api;

/** A malformed request that the code finds by itself, beyond what the schemas of the contract check. */
public class InvalidRequestException extends RuntimeException {

    private final transient InvalidRequest invalid;

    public InvalidRequestException(InvalidRequest invalid) {
        super("The request is malformed: " + invalid.errors());
        this.invalid = invalid;
    }

    public InvalidRequest getInvalid() {
        return invalid;
    }
}
