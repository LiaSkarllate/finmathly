package dev.liaskarllate.finmathly.registry.index;

import java.math.BigInteger;
import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import dev.liaskarllate.finmathly.registry.api.EntityTag;
import dev.liaskarllate.finmathly.registry.api.IndexesApi;
import dev.liaskarllate.finmathly.registry.api.model.IndexDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexInputDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexPageDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexValueDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexValueInputDto;
import dev.liaskarllate.finmathly.registry.api.model.IndexValuePageDto;
import dev.liaskarllate.finmathly.registry.api.model.ListIndexValueVersions200ResponseDto;
import dev.liaskarllate.finmathly.registry.list.CodePageRequest;
import dev.liaskarllate.finmathly.registry.list.Page;

@RestController
class IndexController implements IndexesApi {

    private static final String VALUES_NOT_YET_SERVED = "The operations on the values of an index are not served yet.";

    private final IndexService indexService;

    IndexController(IndexService indexService) {
        this.indexService = indexService;
    }

    @Override
    public ResponseEntity<IndexPageDto> listIndexes(String search, String after, Integer limit) {
        Page<IndexWithLatestReferenceDate, String> page = indexService.list(CodePageRequest.of(search, after, limit));

        return ResponseEntity.ok(new IndexPageDto(page.items().stream().map(IndexDtos::summaryOf).toList(), page.next()));
    }

    @Override
    public ResponseEntity<IndexDto> createIndex(IndexInputDto input) {
        IndexDetails registered = indexService.register(input.getCode(), input.getName(), IndexDtos.valueTypeOf(input));
        URI path = UriComponentsBuilder.fromPath(PATH_GET_INDEX).build(registered.index().getId());

        return withItsVersion(ResponseEntity.created(path), registered);
    }

    @Override
    public ResponseEntity<IndexDto> getIndex(UUID indexId) {
        return withItsVersion(ResponseEntity.ok(), indexService.find(indexId));
    }

    @Override
    public ResponseEntity<IndexDto> replaceIndex(UUID indexId, IndexInputDto input, String ifMatch) {
        BigInteger readVersion = EntityTag.readVersionOf(ifMatch);
        IndexDetails replaced = indexService.replace(indexId, readVersion, input.getCode(), input.getName(), IndexDtos.valueTypeOf(input));

        return withItsVersion(ResponseEntity.ok(), replaced);
    }

    @Override
    public ResponseEntity<Void> deleteIndex(UUID indexId) {
        indexService.delete(indexId);

        return ResponseEntity.noContent().build();
    }

    private static ResponseEntity<IndexDto> withItsVersion(ResponseEntity.BodyBuilder response, IndexDetails details) {
        return response.eTag(EntityTag.of(details.index().getVersion()))
                .body(IndexDtos.bodyOf(details.index(), details.locked(), details.latestReferenceDate()));
    }

    // The contract puts the indexes and their values in one interface. The
    // next part of the stack serves the four operations below.

    @Override
    public ResponseEntity<IndexValuePageDto> listIndexValues(UUID indexId, LocalDate referenceDate, LocalDate before,
            Integer limit) {
        throw new UnsupportedOperationException(VALUES_NOT_YET_SERVED);
    }

    @Override
    public ResponseEntity<IndexValueDto> getIndexValue(UUID indexId, LocalDate referenceDate) {
        throw new UnsupportedOperationException(VALUES_NOT_YET_SERVED);
    }

    @Override
    public ResponseEntity<IndexValueDto> putIndexValue(UUID indexId, LocalDate referenceDate, IndexValueInputDto input,
            String ifMatch, String ifNoneMatch) {
        throw new UnsupportedOperationException(VALUES_NOT_YET_SERVED);
    }

    @Override
    public ResponseEntity<ListIndexValueVersions200ResponseDto> listIndexValueVersions(UUID indexId, LocalDate referenceDate) {
        throw new UnsupportedOperationException(VALUES_NOT_YET_SERVED);
    }
}
