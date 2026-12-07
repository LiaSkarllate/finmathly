package dev.liaskarllate.finmathly.registry.security;

import java.math.BigInteger;
import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import dev.liaskarllate.finmathly.registry.api.EntityTag;
import dev.liaskarllate.finmathly.registry.api.SecuritiesApi;
import dev.liaskarllate.finmathly.registry.api.model.ListSecurityVersions200ResponseDto;
import dev.liaskarllate.finmathly.registry.api.model.SecurityDto;
import dev.liaskarllate.finmathly.registry.api.model.SecurityInputDto;
import dev.liaskarllate.finmathly.registry.api.model.SecurityPageDto;
import dev.liaskarllate.finmathly.registry.api.model.SecuritySnapshotDto;
import dev.liaskarllate.finmathly.registry.api.model.SecurityVersionDto;
import dev.liaskarllate.finmathly.registry.list.CodePageRequest;
import dev.liaskarllate.finmathly.registry.list.Page;
import tools.jackson.databind.json.JsonMapper;

@RestController
class SecurityController implements SecuritiesApi {

    private final SecurityService securityService;
    private final JsonMapper json;

    SecurityController(SecurityService securityService, JsonMapper json) {
        this.securityService = securityService;
        this.json = json;
    }

    @Override
    public ResponseEntity<SecurityPageDto> listSecurities(String search, UUID modalityId, UUID indexId, String after,
            Integer limit) {
        Page<SecuritySummary, String> page = securityService.list(CodePageRequest.of(search, after, limit), modalityId, indexId);
        return ResponseEntity.ok(new SecurityPageDto(page.items().stream().map(SecurityDtos::summaryOf).toList(), page.next()));
    }

    @Override
    public ResponseEntity<SecurityDto> createSecurity(SecurityInputDto input) {
        Security security = securityService.register(input.getCode(), input.getModalityId(), input.getIndexId(),
                (modality, index) -> SecurityDtos.attributesOf(input, modality, index));

        URI path = UriComponentsBuilder.fromPath(PATH_GET_SECURITY).build(security.getId());
        return withItsVersion(ResponseEntity.created(path), security);
    }

    @Override
    public ResponseEntity<SecurityDto> getSecurity(UUID securityId) {
        return withItsVersion(ResponseEntity.ok(), securityService.find(securityId));
    }

    @Override
    public ResponseEntity<SecurityDto> replaceSecurity(UUID securityId, SecurityInputDto input, String ifMatch) {
        BigInteger readVersion = EntityTag.readVersionOf(ifMatch);
        Security security = securityService.replace(securityId, readVersion, input.getCode(), input.getModalityId(),
                input.getIndexId(), (modality, index) -> SecurityDtos.attributesOf(input, modality, index));

        return withItsVersion(ResponseEntity.ok(), security);
    }

    @Override
    public ResponseEntity<ListSecurityVersions200ResponseDto> listSecurityVersions(UUID securityId) {
        List<SecurityVersion> versions = securityService.versionsOf(securityId);
        return ResponseEntity.ok(new ListSecurityVersions200ResponseDto(versions.stream().map(SecurityDtos::summaryOf).toList()));
    }

    @Override
    public ResponseEntity<SecurityVersionDto> getSecurityVersion(UUID securityId, Integer version) {
        SecurityHistory row = securityService.versionOf(securityId, version);

        // The body carries the snapshot as it was stored and published, so it is read from its JSON.
        return ResponseEntity.ok(new SecurityVersionDto(row.getVersion(), row.getCreatedBy(), row.getCreatedAt(),
                row.getPublishedAt(), json.readValue(row.getSnapshot(), SecuritySnapshotDto.class)));
    }

    private static ResponseEntity<SecurityDto> withItsVersion(ResponseEntity.BodyBuilder response, Security security) {
        return response.eTag(EntityTag.of(security.getVersion())).body(SecurityDtos.bodyOf(security));
    }
}
