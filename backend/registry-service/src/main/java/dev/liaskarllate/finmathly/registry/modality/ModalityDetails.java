package dev.liaskarllate.finmathly.registry.modality;

/**
 * A modality with what a response shows beside it, both read in one
 * transaction.
 *
 * @param locked whether securities refer to the modality
 */
public record ModalityDetails(Modality modality, boolean locked) {
}
