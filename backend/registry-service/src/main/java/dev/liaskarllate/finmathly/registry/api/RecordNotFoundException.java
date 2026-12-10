package dev.liaskarllate.finmathly.registry.api;

public class RecordNotFoundException extends RuntimeException {

    /**
     * @param kind the kind of record in the words of the domain, such as modality
     * @param id   what the call names the record by
     */
    public RecordNotFoundException(String kind, Object id) {
        super("No " + kind + " has the id " + id + ". It may have been deleted since the list was read."
                + " Please read the list again.");
    }

    /** @param detail what the call names that does not exist, and what the user can do about it */
    public RecordNotFoundException(String detail) {
        super(detail);
    }
}
