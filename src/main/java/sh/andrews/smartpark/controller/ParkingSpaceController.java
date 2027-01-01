package sh.andrews.smartpark.controller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import sh.andrews.smartpark.dto.request.ParkingSpaceRequestDTO;
import sh.andrews.smartpark.dto.request.ParkingSpaceUpdateRequestDTO;
import sh.andrews.smartpark.dto.response.ParkingSpaceResponseDTO;
import sh.andrews.smartpark.service.ParkingSpaceService;

@RestController
@RequestMapping("/vagas")
public class ParkingSpaceController {

    private final ParkingSpaceService service;

    public ParkingSpaceController(ParkingSpaceService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ParkingSpaceResponseDTO> findAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "code") Pageable pageable) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ParkingSpaceResponseDTO findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ParkingSpaceResponseDTO> create(
            @RequestBody @Valid ParkingSpaceRequestDTO request) {
        ParkingSpaceResponseDTO created = service.register(request);
        return ResponseEntity
                .created(URI.create("/vagas/" + created.getParkingSpaceId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ParkingSpaceResponseDTO update(@PathVariable Integer id,
            @RequestBody @Valid ParkingSpaceUpdateRequestDTO request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Integer id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
