package dev.liaskarllate.finmathly.registry.modality;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
class DayCountConventionConverter implements AttributeConverter<DayCountConvention, String> {

    @Override
    public String convertToDatabaseColumn(DayCountConvention convention) {
        return convention == null ? null : convention.name();
    }

    @Override
    public DayCountConvention convertToEntityAttribute(String name) {
        return name == null ? null : DayCountConvention.named(name);
    }
}
