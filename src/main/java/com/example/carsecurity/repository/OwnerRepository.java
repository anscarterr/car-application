package com.example.carsecurity.repository;

import com.example.carsecurity.domain.Owner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OwnerRepository extends JpaRepository<Owner, Long> {
    Optional<Owner> findFirstByName(String name);
    boolean existsByName(String name);
}

