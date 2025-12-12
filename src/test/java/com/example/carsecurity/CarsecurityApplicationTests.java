package com.example.carsecurity;


import static org.assertj.core.api.Assertions.assertThat;
import com.example.carsecurity.controller.CarController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CarsecurityApplicationTests {

    @Autowired
    private CarController controller;

    @Test
    void contextLoads() {
        assertThat(controller).isNotNull();
    }
}

