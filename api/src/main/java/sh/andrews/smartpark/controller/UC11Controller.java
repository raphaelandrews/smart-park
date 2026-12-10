package sh.andrews.smartpark.controller;

import java.time.LocalDateTime;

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
import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.service.UC11Service;

@Tag(name = "UC11", description = "List payments by period")
@RestController
@RequestMapping("/usecases/uc11")
public class UC11Controller {

  private final UC11Service service;

  public UC11Controller(UC11Service service) {
    this.service = service;
  }

  @Operation(operationId = "findPaymentsByPeriod",
      summary = "List active payments whose payment time is inside a period")
  @GetMapping("/payments/by-payment-period")
  public Page<PaymentResponseDTO> findByPeriod(
      @RequestParam LocalDateTime start,
      @RequestParam LocalDateTime end,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
    return service.findByPeriod(start, end, pageable);
  }
}
