package com.jumio.rideshare.config;

import com.jumio.rideshare.entity.Driver;
import com.jumio.rideshare.entity.User;
import com.jumio.rideshare.entity.Vehicle;
import com.jumio.rideshare.enums.VehicleType;
import com.jumio.rideshare.repository.DriverRepository;
import com.jumio.rideshare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Seeds the H2 in-memory database with sample riders and drivers on startup.
 * Useful for manual testing via the H2 console or Postman.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(UserRepository userRepo, DriverRepository driverRepo) {
        return args -> {
            // --- Seed riders ---
            if (userRepo.count() == 0) {
                User u1 = User.builder()
                        .name("Naveen Kumar").email("naveen@example.com")
                        .phone("9000000001").paymentInfo("UPI-naveen@upi")
                        .walletBalance(500.0).build();
                User u2 = User.builder()
                        .name("Priya Sharma").email("priya@example.com")
                        .phone("9000000002").paymentInfo("CARD-4242")
                        .walletBalance(300.0).build();
                userRepo.save(u1);
                userRepo.save(u2);
                log.info("Seeded 2 riders.");
            }

            // --- Seed drivers ---
            if (driverRepo.count() == 0) {
                // Driver 1 — near Pune city centre
                Vehicle v1 = Vehicle.builder()
                        .vehicleType(VehicleType.SEDAN)
                        .licensePlate("MH12AB1234")
                        .capacity(4)
                        .makeModel("Honda City")
                        .build();
                Driver d1 = Driver.builder()
                        .name("Ramesh Patil").email("ramesh@example.com")
                        .phone("9100000001").vehicle(v1)
                        .currentLatitude(18.5204).currentLongitude(73.8567)
                        .available(true).rating(4.8).ratingCount(120)
                        .walletBalance(0.0).build();

                // Driver 2 — slightly further
                Vehicle v2 = Vehicle.builder()
                        .vehicleType(VehicleType.SUV)
                        .licensePlate("MH12CD5678")
                        .capacity(6)
                        .makeModel("Toyota Innova")
                        .build();
                Driver d2 = Driver.builder()
                        .name("Suresh Jadhav").email("suresh@example.com")
                        .phone("9100000002").vehicle(v2)
                        .currentLatitude(18.5300).currentLongitude(73.8700)
                        .available(true).rating(4.5).ratingCount(80)
                        .walletBalance(0.0).build();

                // Driver 3 — auto rickshaw
                Vehicle v3 = Vehicle.builder()
                        .vehicleType(VehicleType.AUTO_RICKSHAW)
                        .licensePlate("MH12EF9012")
                        .capacity(3)
                        .makeModel("Bajaj RE")
                        .build();
                Driver d3 = Driver.builder()
                        .name("Mahesh Kale").email("mahesh@example.com")
                        .phone("9100000003").vehicle(v3)
                        .currentLatitude(18.5100).currentLongitude(73.8450)
                        .available(true).rating(4.2).ratingCount(200)
                        .walletBalance(0.0).build();

                driverRepo.save(d1);
                driverRepo.save(d2);
                driverRepo.save(d3);
                log.info("Seeded 3 drivers.");
            }
        };
    }
}
