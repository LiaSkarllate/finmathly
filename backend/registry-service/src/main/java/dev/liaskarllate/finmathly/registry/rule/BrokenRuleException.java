package dev.liaskarllate.finmathly.registry.rule;

import java.util.Map;

public class BrokenRuleException extends RuntimeException {

    private final String type;
    private final transient Map<String, Object> fields;

    /**
     * @param type    the name of the rule, in lowercase words joined by hyphens, such as event-out-of-term
     * @param message what happened, why, and how to fix it, starting with "Please"
     * @param fields  the values of the message, each under the name it has in the API
     */
    public BrokenRuleException(String type, String message, Map<String, Object> fields) {
        super(message);
        this.type = type;
        this.fields = Map.copyOf(fields);
    }

    public String getType() {
        return type;
    }

    public Map<String, Object> getFields() {
        return fields;
    }
}
