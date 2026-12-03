package sh.andrews.smartpark.controller;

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
import sh.andrews.smartpark.dto.response.VehicleResponseDTO;
import sh.andrews.smartpark.service.UC07Service;

@Tag(name = "UC07", description = "Search vehicles by model")
@RestController
@RequestMapping("/usecases/uc07")
public class UC07Controller {

  private final UC07Service service;

  public UC07Controller(UC07Service service) {
    this.service = service;
  }

  @Operation(operationId = "findVehiclesByModel", summary = "Search active vehicles by a fragment of their model")
  @GetMapping("/vehicles/by-model")
  public Page<VehicleResponseDTO> findByModel(
      @RequestParam String model,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
    return service.findByModel(model, pageable);
  }
}
