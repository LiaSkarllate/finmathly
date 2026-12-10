package dev.liaskarllate.finmathly.registry.rule;

import java.util.Map;

/**
 * A change that breaks a rule because of another record: its code already
 * belongs to another record of the same kind, or securities or values refer
 * to the modality or the index that it would change or delete.
 */
public class ConflictException extends BrokenRuleException {

    public ConflictException(String type, String message, Map<String, Object> fields) {
        super(type, message, fields);
    }
}
