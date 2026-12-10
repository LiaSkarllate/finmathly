package dev.liaskarllate.finmathly.calculation.index;

public interface IndexValueWriter {

    /**
     * Writes the index value only if none of its index and reference date is
     * stored or its version is higher than the stored one. An older or a
     * repeated value is discarded, and that is no error.
     */
    void saveIfNewer(IndexValue indexValue);
}
