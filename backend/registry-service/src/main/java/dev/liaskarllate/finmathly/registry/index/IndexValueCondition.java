package dev.liaskarllate.finmathly.registry.index;

import java.math.BigInteger;
import java.util.Optional;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.registry.api.EntityTag;
import dev.liaskarllate.finmathly.registry.api.InvalidRequest;
import dev.liaskarllate.finmathly.registry.api.InvalidRequest.Reason;
import dev.liaskarllate.finmathly.registry.api.InvalidRequestException;
import dev.liaskarllate.finmathly.registry.api.PreconditionRequiredException;
import dev.liaskarllate.finmathly.registry.version.VersionConflictException;

/**
 * The condition under which a call adds or corrects an index value, which
 * its If-Match and If-None-Match headers carry.
 *
 * @param readVersion the version over which the user made a correction, or null when the call names none
 * @param noValueYet  whether the call applies only while the reference date has no value
 */
public record IndexValueCondition(@Nullable BigInteger readVersion, boolean noValueYet) {

    private static final String ANY_VALUE = "*";

    /**
     * Reads the condition from the headers of a call. A call with neither
     * header is refused, so that none skips the check by accident. The
     * contract allows only * in If-None-Match, so any other content is
     * malformed.
     */
    public static IndexValueCondition of(@Nullable String ifMatch, @Nullable String ifNoneMatch) {
        if (ifMatch == null && ifNoneMatch == null) {
            throw new PreconditionRequiredException("Please send the version that was read in the If-Match header,"
                    + " or If-None-Match: * to add a value that does not exist yet.");
        }
        if (ifNoneMatch != null && !ifNoneMatch.equals(ANY_VALUE)) {
            throw new InvalidRequestException(new InvalidRequest("If-None-Match", Reason.FORMAT));
        }

        return new IndexValueCondition(ifMatch == null ? null : EntityTag.readVersionOf(ifMatch), ifNoneMatch != null);
    }

    /**
     * Refuses the call when the condition does not hold for the value stored
     * for its reference date, if any. HTTP checks If-Match first, so a call
     * with both headers always fails: a value that passes If-Match exists,
     * and If-None-Match refuses a value that exists.
     */
    void requireMetBy(Optional<IndexValue> stored) {
        if (readVersion != null) {
            stored.orElseThrow(() -> new VersionConflictException(readVersion, null, null, null)).requireVersion(readVersion);
        }
        if (noValueYet && stored.isPresent()) {
            IndexValue added = stored.get();
            throw new VersionConflictException(null, added.getVersion(), added.getUpdatedBy(), added.getUpdatedAt());
        }
    }
}
