package sh.andrews.smartpark.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC04Service;

@Tag(name = "UC04", description = "Find a ticket by QR Code token")
@RestController
@RequestMapping("/usecases/uc04")
public class UC04Controller {

  private final UC04Service service;

  public UC04Controller(UC04Service service) {
    this.service = service;
  }

  @Operation(operationId = "findTicketByToken", summary = "Find an active ticket by its QR Code token")
  @GetMapping("/tickets/by-token/{token}")
  public TicketResponseDTO findByToken(@PathVariable UUID token) {
    return service.findByToken(token);
  }
}
