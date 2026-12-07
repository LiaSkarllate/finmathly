package dev.liaskarllate.finmathly.registry.modality;

import java.math.BigInteger;
import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import dev.liaskarllate.finmathly.registry.api.EntityTag;
import dev.liaskarllate.finmathly.registry.api.ModalitiesApi;
import dev.liaskarllate.finmathly.registry.api.model.ModalityDto;
import dev.liaskarllate.finmathly.registry.api.model.ModalityInputDto;
import dev.liaskarllate.finmathly.registry.api.model.ModalityPageDto;
import dev.liaskarllate.finmathly.registry.list.CodePageRequest;
import dev.liaskarllate.finmathly.registry.list.Page;

@RestController
class ModalityController implements ModalitiesApi {

    private final ModalityService modalityService;

    ModalityController(ModalityService modalityService) {
        this.modalityService = modalityService;
    }

    @Override
    public ResponseEntity<ModalityPageDto> listModalities(String search, String after, Integer limit) {
        Page<Modality, String> page = modalityService.list(CodePageRequest.of(search, after, limit));

        return ResponseEntity.ok(new ModalityPageDto(page.items().stream().map(ModalityDtos::summaryOf).toList(), page.next()));
    }

    @Override
    public ResponseEntity<ModalityDto> createModality(ModalityInputDto input) {
        ModalityDetails registered = modalityService.register(input.getCode(), input.getName(), ModalityDtos.rulesOf(input));
        URI path = UriComponentsBuilder.fromPath(PATH_GET_MODALITY).build(registered.modality().getId());

        return withItsVersion(ResponseEntity.created(path), registered);
    }

    @Override
    public ResponseEntity<ModalityDto> getModality(UUID modalityId) {
        return withItsVersion(ResponseEntity.ok(), modalityService.find(modalityId));
    }

    @Override
    public ResponseEntity<ModalityDto> replaceModality(UUID modalityId, ModalityInputDto input, String ifMatch) {
        BigInteger readVersion = EntityTag.readVersionOf(ifMatch);
        ModalityDetails replaced = modalityService.replace(modalityId, readVersion, input.getCode(), input.getName(),
                () -> ModalityDtos.rulesOf(input));

        return withItsVersion(ResponseEntity.ok(), replaced);
    }

    @Override
    public ResponseEntity<Void> deleteModality(UUID modalityId) {
        modalityService.delete(modalityId);

        return ResponseEntity.noContent().build();
    }

    private static ResponseEntity<ModalityDto> withItsVersion(ResponseEntity.BodyBuilder response, ModalityDetails details) {
        return response.eTag(EntityTag.of(details.modality().getVersion()))
                .body(ModalityDtos.bodyOf(details.modality(), details.locked()));
    }
}
