package dev.liaskarllate.finmathly.registry.index;

import java.math.BigInteger;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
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

    private final IndexService indexService;
    private final IndexValueService indexValueService;

    IndexController(IndexService indexService, IndexValueService indexValueService) {
        this.indexService = indexService;
        this.indexValueService = indexValueService;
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

    @Override
    public ResponseEntity<IndexValuePageDto> listIndexValues(UUID indexId, LocalDate referenceDate, LocalDate before,
            Integer limit) {
        Page<IndexValue, LocalDate> page = indexValueService.list(indexId, referenceDate, before, limit);
        return ResponseEntity.ok(new IndexValuePageDto(page.items().stream().map(IndexValueDtos::bodyOf).toList(), page.next()));
    }

    @Override
    public ResponseEntity<IndexValueDto> getIndexValue(UUID indexId, LocalDate referenceDate) {
        return withItsVersion(ResponseEntity.ok(), indexValueService.find(indexId, referenceDate));
    }

    @Override
    public ResponseEntity<IndexValueDto> putIndexValue(UUID indexId, LocalDate referenceDate, IndexValueInputDto input,
            String ifMatch, String ifNoneMatch) {
        IndexValueCondition condition = IndexValueCondition.of(ifMatch, ifNoneMatch);
        IndexValue indexValue = indexValueService.put(indexId, referenceDate, input.getValue(), condition);

        // A call that passes the condition of a date without a value has added the value.
        if (condition.noValueYet()) {
            URI path = UriComponentsBuilder.fromPath(PATH_GET_INDEX_VALUE).build(indexId, referenceDate);
            return withItsVersion(ResponseEntity.created(path), indexValue);
        }
        return withItsVersion(ResponseEntity.ok(), indexValue);
    }

    @Override
    public ResponseEntity<ListIndexValueVersions200ResponseDto> listIndexValueVersions(UUID indexId, LocalDate referenceDate) {
        List<IndexValueVersion> versions = indexValueService.versionsOf(indexId, referenceDate);
        return ResponseEntity.ok(new ListIndexValueVersions200ResponseDto(versions.stream().map(IndexValueDtos::bodyOf).toList()));
    }

    private ResponseEntity<IndexValueDto> withItsVersion(ResponseEntity.BodyBuilder response, IndexValue indexValue) {
        return response.eTag(EntityTag.of(indexValue.getVersion())).body(IndexValueDtos.bodyOf(indexValue));
    }
}
