package com.example.nosql_injection;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        userRepository.deleteAll();

        String adminPassword = "SuperSecretPassword_" + UUID.randomUUID();
        userRepository.save(new User("admin", adminPassword));
        userRepository.save(new User("user", "password123"));

        System.out.println("--- Dữ liệu mẫu đã được khởi tạo ---");
        System.out.println("Tài khoản admin có mật khẩu: " + adminPassword);
        System.out.println("------------------------------------");
    }
}