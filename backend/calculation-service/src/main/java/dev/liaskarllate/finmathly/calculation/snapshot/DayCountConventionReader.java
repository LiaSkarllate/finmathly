package dev.liaskarllate.finmathly.calculation.snapshot;

import dev.liaskarllate.finmathly.calculation.daycount.DayCountConvention;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

// A day count convention is one of two types, so Jackson cannot tell by
// itself which of them a name belongs to.
class DayCountConventionReader extends StdDeserializer<DayCountConvention> {

    DayCountConventionReader() {
        super(DayCountConvention.class);
    }

    @Override
    public DayCountConvention deserialize(JsonParser parser, DeserializationContext context) {
        if (!parser.hasToken(JsonToken.VALUE_STRING)) {
            return (DayCountConvention) context.handleUnexpectedToken(DayCountConvention.class, parser);
        }
        String name = parser.getString();
        try {
            return DayCountConvention.named(name);
        } catch (IllegalArgumentException unknown) {
            throw context.weirdStringException(name, DayCountConvention.class, "not the name of a day count convention");
        }
    }
}
