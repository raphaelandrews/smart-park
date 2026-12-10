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
import sh.andrews.smartpark.dto.request.PaymentRequestDTO;
import sh.andrews.smartpark.dto.request.TicketRequestDTO;
import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC12Service;

@Tag(name = "UC12", description = "Validate ticket and payment time")
@RestController
@RequestMapping("/usecases/uc12")
public class UC12Controller {

  private final UC12Service service;

  public UC12Controller(UC12Service service) {
    this.service = service;
  }

  @Operation(operationId = "createTicket", summary = "Create a ticket after validating its time sequence")
  @PostMapping("/tickets")
  public ResponseEntity<TicketResponseDTO> createTicket(
      @RequestBody @Valid TicketRequestDTO request) {
    TicketResponseDTO created = service.createTicket(request);
    return ResponseEntity
        .created(URI.create("/usecases/uc12/tickets/" + created.getId()))
        .body(created);
  }

  @Operation(operationId = "updateTicket", summary = "Update a ticket after validating its time sequence")
  @PutMapping("/tickets/{id}")
  public TicketResponseDTO updateTicket(
      @PathVariable Long id,
      @RequestBody @Valid TicketRequestDTO request) {
    return service.updateTicket(id, request);
  }

  @Operation(operationId = "createPayment", summary = "Create a payment after validating its time sequence")
  @PostMapping("/payments")
  public ResponseEntity<PaymentResponseDTO> createPayment(
      @RequestBody @Valid PaymentRequestDTO request) {
    PaymentResponseDTO created = service.createPayment(request);
    return ResponseEntity
        .created(URI.create("/usecases/uc12/payments/" + created.getId()))
        .body(created);
  }

  @Operation(operationId = "updatePayment", summary = "Update a payment after validating its time sequence")
  @PutMapping("/payments/{id}")
  public PaymentResponseDTO updatePayment(
      @PathVariable Long id,
      @RequestBody @Valid PaymentRequestDTO request) {
    return service.updatePayment(id, request);
  }
}
