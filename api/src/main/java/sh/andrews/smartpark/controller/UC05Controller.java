package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import sh.andrews.smartpark.dto.response.PaymentResponseDTO;
import sh.andrews.smartpark.service.UC05Service;

@Tag(name = "UC05", description = "Find the payment of a ticket")
@RestController
@RequestMapping("/usecases/uc05")
public class UC05Controller {

  private final UC05Service service;

  public UC05Controller(UC05Service service) {
    this.service = service;
  }

  @Operation(operationId = "findPaymentByTicket", summary = "Find the active payment of an active ticket")
  @GetMapping("/payments/by-ticket/{ticketId}")
  public PaymentResponseDTO findByTicket(@PathVariable Long ticketId) {
    return service.findByTicket(ticketId);
  }
}
