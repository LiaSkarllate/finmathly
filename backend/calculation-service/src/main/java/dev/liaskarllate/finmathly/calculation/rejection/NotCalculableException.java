package dev.liaskarllate.finmathly.calculation.rejection;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** A reason for which the calculation service rejects a request, instead of answering with a wrong price. */
public class NotCalculableException extends RuntimeException {

    private final String type;
    private final transient Map<String, Object> fields;

    /**
     * @param type    the name of the reason, in lowercase words joined by hyphens, such as index-value-missing
     * @param message what happened, why, and how to fix it, starting with "Please"
     * @param fields  the values of the message, each under the name it has in the API, null for one without a value
     */
    public NotCalculableException(String type, String message, Map<String, Object> fields) {
        super(message);
        this.type = type;
        this.fields = Collections.unmodifiableMap(new HashMap<>(fields));
    }

    public String getType() {
        return type;
    }

    public Map<String, Object> getFields() {
        return fields;
    }
}
