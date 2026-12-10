package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import sh.andrews.smartpark.dto.request.TicketParkingSpaceRequestDTO;
import sh.andrews.smartpark.dto.response.TicketResponseDTO;
import sh.andrews.smartpark.service.UC15Service;

@Tag(name = "UC15", description = "Assign or remove the parking space of a ticket")
@RestController
@RequestMapping("/usecases/uc15")
public class UC15Controller {

  private final UC15Service service;

  public UC15Controller(UC15Service service) {
    this.service = service;
  }

  @Operation(operationId = "updateTicketParkingSpace", summary = "Assign a free parking space or remove it with null")
  @PatchMapping("/tickets/{id}/parking-space")
  public TicketResponseDTO updateParkingSpace(
      @PathVariable Long id,
      @RequestBody TicketParkingSpaceRequestDTO request) {
    return service.updateParkingSpace(id, request);
  }
}
