package sh.andrews.smartpark.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import sh.andrews.smartpark.dto.response.VehicleResponseDTO;
import sh.andrews.smartpark.service.UC01Service;

@Tag(name = "UC01", description = "Find a vehicle by license plate")
@RestController
@RequestMapping("/usecases/uc01")
public class UC01Controller {

  private final UC01Service service;

  public UC01Controller(UC01Service service) {
    this.service = service;
  }

  @Operation(operationId = "findVehicleByLicensePlate", summary = "Find an active vehicle by its normalized license plate")
  @GetMapping("/vehicles/by-license-plate")
  public VehicleResponseDTO findByLicensePlate(@RequestParam String licensePlate) {
    return service.findByLicensePlate(licensePlate);
  }
}
