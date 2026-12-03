package sh.andrews.smartpark.controller;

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
import sh.andrews.smartpark.service.UC08Service;

@Tag(name = "UC08", description = "Search tariffs by tolerance")
@RestController
@RequestMapping("/usecases/uc08")
public class UC08Controller {

  private final UC08Service service;

  public UC08Controller(UC08Service service) {
    this.service = service;
  }

  @Operation(operationId = "findTariffsByTolerance", summary = "List active tariffs whose tolerance is inside a range")
  @GetMapping("/tariffs/by-tolerance")
  public Page<TariffResponseDTO> findByTolerance(
      @RequestParam Integer minMinutes,
      @RequestParam Integer maxMinutes,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
    return service.findByTolerance(minMinutes, maxMinutes, pageable);
  }
}
