package dev.liaskarllate.finmathly.registry.api;

import java.math.BigInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.lang.Nullable;

import dev.liaskarllate.finmathly.registry.api.InvalidRequest.Reason;

/** The version of a record as HTTP carries it: a strong entity tag, such as "3". */
public final class EntityTag {

    private static final Pattern ONE_STRONG_TAG = Pattern.compile("\"([1-9][0-9]*)\"");

    private EntityTag() {
    }

    public static String of(int version) {
        return "\"" + version + "\"";
    }

    /**
     * Reads the version that the user read from the If-Match header of a
     * change. A change without the header is refused, so that none skips the
     * check of the version by accident. The header must carry exactly one
     * strong entity tag: HTTP also allows * and a list of tags, and either
     * would let a change skip that check, so both are malformed.
     */
    public static BigInteger readVersionOf(@Nullable String ifMatch) {
        if (ifMatch == null) {
            throw new PreconditionRequiredException();
        }

        Matcher tag = ONE_STRONG_TAG.matcher(ifMatch);
        if (!tag.matches()) {
            throw new InvalidRequestException(new InvalidRequest("If-Match", Reason.FORMAT));
        }

        return new BigInteger(tag.group(1));
    }
}
