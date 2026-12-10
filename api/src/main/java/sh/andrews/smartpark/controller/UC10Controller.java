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
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC10Service;

@Tag(name = "UC10", description = "List tickets by entry period")
@RestController
@RequestMapping("/usecases/uc10")
public class UC10Controller {

  private final UC10Service service;

  public UC10Controller(UC10Service service) {
    this.service = service;
  }

  @Operation(operationId = "findTicketsByEntryPeriod",
      summary = "List active tickets whose entry time is inside a period")
  @GetMapping("/tickets/by-entry-period")
  public Page<TicketResponseDTO> findByEntryPeriod(
      @RequestParam LocalDateTime start,
      @RequestParam LocalDateTime end,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
    return service.findByEntryPeriod(start, end, pageable);
  }
}
