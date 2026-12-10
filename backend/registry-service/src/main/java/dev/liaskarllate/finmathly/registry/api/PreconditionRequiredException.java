package dev.liaskarllate.finmathly.registry.api;

public class PreconditionRequiredException extends RuntimeException {

    public PreconditionRequiredException() {
        this("Please send the version that was read in the If-Match header.");
    }

    /** @param fix what the client sends to give the change its condition */
    public PreconditionRequiredException(String fix) {
        super("The change carries no condition, so it could undo a change that someone else saved. " + fix);
    }
}
