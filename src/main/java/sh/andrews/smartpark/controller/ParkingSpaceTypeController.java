package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.ParkingSpaceTypeRequestDTO;
import sh.andrews.smartpark.dto.request.ParkingSpaceTypeUpdateRequestDTO;
import sh.andrews.smartpark.dto.response.ParkingSpaceTypeResponseDTO;
import sh.andrews.smartpark.service.ParkingSpaceTypeService;

@RestController
@RequestMapping("/tipos-vaga")
public class ParkingSpaceTypeController {

    private final ParkingSpaceTypeService service;

    public ParkingSpaceTypeController(ParkingSpaceTypeService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ParkingSpaceTypeResponseDTO> findAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ParkingSpaceTypeResponseDTO findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ParkingSpaceTypeResponseDTO> create(
            @RequestBody @Valid ParkingSpaceTypeRequestDTO request) {
        ParkingSpaceTypeResponseDTO created = service.register(request);
        return ResponseEntity
                .created(URI.create("/tipos-vaga/" + created.getParkingSpaceTypeId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ParkingSpaceTypeResponseDTO update(@PathVariable Integer id,
            @RequestBody @Valid ParkingSpaceTypeUpdateRequestDTO request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Integer id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
