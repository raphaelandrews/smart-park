package sh.andrews.smartpark.controller;

import java.math.BigDecimal;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import sh.andrews.smartpark.dto.response.TariffResponseDTO;
import sh.andrews.smartpark.service.UC03Service;

@Tag(name = "UC03", description = "Search tariffs by price range")
@RestController
@RequestMapping("/usecases/uc03")
public class UC03Controller {

  private final UC03Service service;

  public UC03Controller(UC03Service service) {
    this.service = service;
  }

  @Operation(operationId = "findTariffsByPriceRange", summary = "List active tariffs whose first-hour rate is inside a range")
  @GetMapping("/tariffs/by-price-range")
  public Page<TariffResponseDTO> findByPriceRange(
      @RequestParam BigDecimal minimum,
      @RequestParam BigDecimal maximum,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
    return service.findByPriceRange(minimum, maximum, pageable);
  }
}
