package com.example.carsecurity;

import com.example.carsecurity.domain.AppUser;
import com.example.carsecurity.domain.Car;
import com.example.carsecurity.domain.Owner;
import com.example.carsecurity.repository.AppUserRepository;
import com.example.carsecurity.repository.CarRepository;
import com.example.carsecurity.repository.OwnerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EntityScan(basePackages = {"com.example.carsecurity.domain"})
@EnableJpaRepositories(basePackages = {"com.example.carsecurity.repository"})
public class CarsecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarsecurityApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(CarRepository carRepo, OwnerRepository ownerRepo, AppUserRepository userRepo, PasswordEncoder encoder) {
        return args -> {
            // OWNER 1
            Owner o1 = ownerRepo.findFirstByName("Lebron").orElseGet(() -> {
                Owner newO = new Owner();
                newO.setName("Lebron");
                return ownerRepo.save(newO);
            });

            // OWNER 2
            Owner o2 = ownerRepo.findFirstByName("Ronaldo").orElseGet(() -> {
                Owner newO = new Owner();
                newO.setName("Ronaldo");
                return ownerRepo.save(newO);
            });

            // CAR 1 - используем registrationNumber если он уникален, иначе проверяем по brand+model+modelYear
            if (!carRepo.existsByRegistrationNumber("NA-LEB-2020")) {
                Car c1 = new Car();
                c1.setBrand("Nissan");
                c1.setModel("Skyline");
                c1.setColor("White");
                c1.setModelYear(2020);
                c1.setPrice(75000);
                c1.setRegistrationNumber("NA-LEB-2020");
                c1.setOwner(o1);
                carRepo.save(c1);
            } else if (!carRepo.existsByBrandAndModelAndModelYear("Nissan", "Skyline", 2020)) {
                // на случай, если регистрация отсутствует — альтернативная проверка
                // (можно пропустить)
            }

            // CAR 2
            if (!carRepo.existsByRegistrationNumber("NA-RON-2016")) {
                Car c2 = new Car();
                c2.setBrand("Lamborghini");
                c2.setModel("Urus");
                c2.setColor("Green");
                c2.setModelYear(2016);
                c2.setPrice(120000);
                c2.setRegistrationNumber("NA-RON-2016");
                c2.setOwner(o2);
                carRepo.save(c2);
            }

            // ADMIN user: проверяем по username
            if (userRepo.findByUsername("admin").isEmpty()) {
                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("adminpass"));
                admin.setRoles("ROLE_USER,ROLE_ADMIN");
                userRepo.save(admin);
            }
        };
    }



}
