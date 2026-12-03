package sh.andrews.smartpark.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import sh.andrews.smartpark.dto.response.ParkingSpaceResponseDTO;
import sh.andrews.smartpark.service.UC02Service;

@Tag(name = "UC02", description = "List parking spaces by type")
@RestController
@RequestMapping("/usecases/uc02")
public class UC02Controller {

  private final UC02Service service;

  public UC02Controller(UC02Service service) {
    this.service = service;
  }

  @Operation(operationId = "findParkingSpacesByType", summary = "List active parking spaces of an active parking space type")
  @GetMapping("/parking-spaces/by-type/{typeId}")
  public Page<ParkingSpaceResponseDTO> findByType(
      @PathVariable Long typeId,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
    return service.findByType(typeId, pageable);
  }
}
