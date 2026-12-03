package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import sh.andrews.smartpark.dto.request.ParkingSpaceBlockRequestDTO;
import sh.andrews.smartpark.dto.response.ParkingSpaceResponseDTO;
import sh.andrews.smartpark.service.UC09Service;

@Tag(name = "UC09", description = "Block or release a parking space")
@RestController
@RequestMapping("/usecases/uc09")
public class UC09Controller {

  private final UC09Service service;

  public UC09Controller(UC09Service service) {
    this.service = service;
  }

  @Operation(operationId = "updateParkingSpaceBlock", summary = "Block a parking space or release it")
  @PatchMapping("/parking-spaces/{id}/block")
  public ParkingSpaceResponseDTO updateBlock(
      @PathVariable Long id,
      @RequestBody ParkingSpaceBlockRequestDTO request) {
    return service.updateBlock(id, request);
  }
}
