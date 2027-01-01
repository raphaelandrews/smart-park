package sh.andrews.smartpark.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sh.andrews.smartpark.service.UC20Service;

@RestController
@RequestMapping("/usecases/uc20")
public class UC20Controller {

    private final UC20Service service;

    public UC20Controller(UC20Service service) {
        this.service = service;
    }

    @DeleteMapping("/tarifas/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Integer id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
