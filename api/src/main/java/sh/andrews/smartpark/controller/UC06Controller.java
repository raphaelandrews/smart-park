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
import sh.andrews.smartpark.dto.response.ParkingSpaceTypeResponseDTO;
import sh.andrews.smartpark.service.UC06Service;

@Tag(name = "UC06", description = "Filter types by credential")
@RestController
@RequestMapping("/usecases/uc06")
public class UC06Controller {

  private final UC06Service service;

  public UC06Controller(UC06Service service) {
    this.service = service;
  }

  @Operation(operationId = "findParkingSpaceTypesByCredential", summary = "List active parking space types by credential requirement")
  @GetMapping("/parking-space-types/by-credential")
  public Page<ParkingSpaceTypeResponseDTO> findByCredentialRequirement(
      @RequestParam String requiresCredential,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
    return service.findByCredentialRequirement(requiresCredential, pageable);
  }
}
