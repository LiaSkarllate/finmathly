package dev.liaskarllate.finmathly.registry.index;

import dev.liaskarllate.finmathly.registry.version.VersionedEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "index")
public class Index extends VersionedEntity {

    private String code;
    private String name;

    @Enumerated(EnumType.STRING)
    private IndexValueType valueType;

    protected Index() {
    }

    public Index(String code, String name, IndexValueType valueType) {
        replace(code, name, valueType);
    }

    /** Replaces everything that a user registers in an index. */
    public void replace(String code, String name, IndexValueType valueType) {
        this.code = code;
        this.name = name;
        this.valueType = valueType;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public IndexValueType getValueType() {
        return valueType;
    }
}
