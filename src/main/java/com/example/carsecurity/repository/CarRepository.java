package com.example.carsecurity.repository;

import com.example.carsecurity.domain.Car;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long> {
    Optional<Car> findByRegistrationNumber(String registrationNumber);
    boolean existsByRegistrationNumber(String registrationNumber);
    boolean existsByBrandAndModelAndModelYear(String brand, String model, Integer modelYear);
}

