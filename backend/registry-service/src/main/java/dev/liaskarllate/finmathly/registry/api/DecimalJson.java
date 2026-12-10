package dev.liaskarllate.finmathly.registry.api;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import org.springframework.boot.jackson.JacksonComponent;

import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.ser.std.StdSerializer;

@JacksonComponent
public class DecimalJson {

    // The pattern of the Decimal schema of the contract, which the generated
    // classes cannot carry once a decimal is a BigDecimal.
    private static final Pattern PLAIN_DECIMAL = Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?");

    private DecimalJson() {
    }

    public static class Reader extends StdDeserializer<BigDecimal> {

        public Reader() {
            super(BigDecimal.class);
        }

        /**
         * Reads a decimal from a JSON string, with the places it was written
         * with. Rejects a JSON number, which may already have lost digits, a
         * string that is not a plain decimal number, and one longer than the
         * most characters that Jackson accepts in a JSON number.
         */
        @Override
        public BigDecimal deserialize(JsonParser parser, DeserializationContext context) {
            if (!parser.hasToken(JsonToken.VALUE_STRING)) {
                return (BigDecimal) context.handleUnexpectedToken(BigDecimal.class, parser);
            }

            String text = parser.getString();

            // BigDecimal takes long to read millions of digits, so a decimal
            // in a string keeps the limit of length of a JSON number.
            if (text.length() > parser.streamReadConstraints().getMaxNumberLength()) {
                throw context.weirdStringException(text, BigDecimal.class, "longer than a number may be");
            }

            if (!PLAIN_DECIMAL.matcher(text).matches()) {
                throw context.weirdStringException(text, BigDecimal.class, "not a plain decimal number");
            }

            return new BigDecimal(text);
        }
    }

    public static class Writer extends StdSerializer<BigDecimal> {

        public Writer() {
            super(BigDecimal.class);
        }

        @Override
        public void serialize(BigDecimal value, JsonGenerator generator, SerializationContext context) {
            generator.writeString(value.toPlainString());
        }
    }
}
