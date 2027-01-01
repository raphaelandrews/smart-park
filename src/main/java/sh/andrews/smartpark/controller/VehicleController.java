package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.VehicleRequestDTO;
import sh.andrews.smartpark.dto.request.VehicleUpdateRequestDTO;
import sh.andrews.smartpark.dto.response.VehicleResponseDTO;
import sh.andrews.smartpark.service.VehicleService;

@RestController
@RequestMapping("/veiculos")
public class VehicleController {

    private final VehicleService service;

    public VehicleController(VehicleService service) {
        this.service = service;
    }

    @GetMapping
    public Page<VehicleResponseDTO> findAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "model") Pageable pageable) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    public VehicleResponseDTO findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<VehicleResponseDTO> create(@RequestBody @Valid VehicleRequestDTO request) {
        VehicleResponseDTO created = service.register(request);
        return ResponseEntity
                .created(URI.create("/veiculos/" + created.getVehicleId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public VehicleResponseDTO update(@PathVariable Integer id,
            @RequestBody @Valid VehicleUpdateRequestDTO request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Integer id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
