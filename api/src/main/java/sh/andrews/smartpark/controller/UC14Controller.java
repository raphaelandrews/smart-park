package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC14Service;

@Tag(name = "UC14", description = "Prevent more than one open ticket per vehicle")
@RestController
@RequestMapping("/usecases/uc14")
public class UC14Controller {

  private final UC14Service service;

  public UC14Controller(UC14Service service) {
    this.service = service;
  }

  @Operation(operationId = "createTicket", summary = "Create a ticket if the vehicle has no other open ticket")
  @PostMapping("/tickets")
  public ResponseEntity<TicketResponseDTO> createTicket(
      @RequestBody @Valid TicketRequestDTO request) {
    TicketResponseDTO created = service.createTicket(request);
    return ResponseEntity
        .created(URI.create("/usecases/uc14/tickets/" + created.getId()))
        .body(created);
  }

  @Operation(operationId = "updateTicket", summary = "Update a ticket if the vehicle has no other open ticket")
  @PutMapping("/tickets/{id}")
  public TicketResponseDTO updateTicket(
      @PathVariable Long id,
      @RequestBody @Valid TicketRequestDTO request) {
    return service.updateTicket(id, request);
  }
}
