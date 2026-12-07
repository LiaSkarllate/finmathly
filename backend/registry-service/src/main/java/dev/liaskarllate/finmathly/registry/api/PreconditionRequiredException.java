package dev.liaskarllate.finmathly.registry.api;

public class PreconditionRequiredException extends RuntimeException {

    public PreconditionRequiredException() {
        super("The change carries no condition, so it could undo a change that someone else saved."
                + " Please send the version that was read in the If-Match header.");
    }
}
