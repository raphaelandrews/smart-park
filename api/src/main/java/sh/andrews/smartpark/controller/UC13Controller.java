package sh.andrews.smartpark.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import sh.andrews.smartpark.dto.response.VehicleTypeTotalResponseDTO;
import sh.andrews.smartpark.service.UC13Service;

@Tag(name = "UC13", description = "Count active vehicles by type")
@RestController
@RequestMapping("/usecases/uc13")
public class UC13Controller {

  private final UC13Service service;

  public UC13Controller(UC13Service service) {
    this.service = service;
  }

  @Operation(operationId = "findVehicleTotalsByType", summary = "Count active vehicles by type")
  @GetMapping("/vehicles/totals-by-type")
  public List<VehicleTypeTotalResponseDTO> findTotalsByType() {
    return service.findTotalsByType();
  }
}
