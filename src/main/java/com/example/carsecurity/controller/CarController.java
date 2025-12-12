package com.example.carsecurity.controller;


import com.example.carsecurity.domain.Car;
import com.example.carsecurity.domain.Owner;
import com.example.carsecurity.repository.CarRepository;
import com.example.carsecurity.repository.OwnerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {
    private final CarRepository repo;
    private final OwnerRepository ownerRepo;

    public CarController(CarRepository carRepo, OwnerRepository ownerRepo) {
        this.repo = carRepo;
        this.ownerRepo = ownerRepo;
    }

    @GetMapping
    public List<Car> list() { return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Car> get(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Car create(@RequestBody Car car) {
        if (car.getOwner() != null && car.getOwner().getName() != null) {
            Owner owner = ownerRepo.findFirstByName(car.getOwner().getName())
                    .orElseGet(() -> ownerRepo.save(new Owner(null, car.getOwner().getName())));
            car.setOwner(owner);
        }
        return repo.save(car);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Car> update(@PathVariable Long id, @RequestBody Car car) {
        return repo.findById(id).map(existing -> {
            existing.setBrand(car.getBrand());
            existing.setModel(car.getModel());
            existing.setColor(car.getColor());
            existing.setRegistrationNumber(car.getRegistrationNumber());
            existing.setModelYear(car.getModelYear());
            existing.setPrice(car.getPrice());

            if (car.getOwner() != null && car.getOwner().getName() != null) {
                Owner owner = ownerRepo.findFirstByName(car.getOwner().getName())
                        .orElseGet(() -> ownerRepo.save(new Owner(null, car.getOwner().getName())));
                existing.setOwner(owner);
            }

            return ResponseEntity.ok(repo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.ok().build();
    }
}

