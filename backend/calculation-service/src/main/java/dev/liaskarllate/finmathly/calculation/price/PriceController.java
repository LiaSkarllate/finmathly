package dev.liaskarllate.finmathly.calculation.price;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import dev.liaskarllate.finmathly.calculation.api.PricesApi;
import dev.liaskarllate.finmathly.calculation.api.model.ListCalculableSecurities200ResponseDto;
import dev.liaskarllate.finmathly.calculation.api.model.PriceResultDto;
import dev.liaskarllate.finmathly.calculation.security.CalculableSecurityService;

@RestController
class PriceController implements PricesApi {

    private final PriceService priceService;
    private final CalculableSecurityService calculableSecurityService;

    PriceController(PriceService priceService, CalculableSecurityService calculableSecurityService) {
        this.priceService = priceService;
        this.calculableSecurityService = calculableSecurityService;
    }

    @Override
    public ResponseEntity<PriceResultDto> calculatePrices(LocalDate calculationDate, UUID securityId, BigDecimal marketRate) {
        return ResponseEntity.ok(PriceDtos.bodyOf(priceService.calculate(securityId, calculationDate, marketRate)));
    }

    @Override
    public ResponseEntity<ListCalculableSecurities200ResponseDto> listCalculableSecurities() {
        return ResponseEntity.ok(new ListCalculableSecurities200ResponseDto(
                calculableSecurityService.list().stream().map(PriceDtos::bodyOf).toList()));
    }
}
