package dev.liaskarllate.finmathly.calculation.security;

import java.util.UUID;

/** No snapshot of the security has reached the calculation service. */
public class SecurityNotFoundException extends RuntimeException {

    public SecurityNotFoundException(UUID securityId) {
        super("No security with the id " + securityId + " has reached the calculation service."
                + " It may not exist, or its snapshot may still be on its way. Please read the list of securities again.");
    }
}
