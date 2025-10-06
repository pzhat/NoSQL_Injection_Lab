package com.example.nosql_injection;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MongoTemplate mongoTemplate;

    public AuthController(UserRepository userRepository, MongoTemplate mongoTemplate) {
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping("/")
    public String showIndexPage() {
        return "index";
    }

    @PostMapping("/api/challenge1/login")
    @ResponseBody
    public ResponseEntity<String> challenge1(@RequestBody JsonNode payload) {
        try {
            String username = payload.get("username").asText();
            Object password = objectMapper.convertValue(payload.get("password"), Object.class);
            return performLogin(username, password);
        } catch (Exception e) {
            return ResponseEntity.status(400).body("JSON payload không hợp lệ.");
        }
    }

    @PostMapping("/api/challenge2/login")
    @ResponseBody
    public ResponseEntity<String> challenge2(HttpServletRequest request) {
        try {
            String rawPayload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (rawPayload.contains("$")) {
                return ResponseEntity.status(400).body("Payload chứa ký tự không hợp lệ ($)!");
            }
            JsonNode node = objectMapper.readTree(rawPayload);
            String username = node.get("username").asText();
            Object password = objectMapper.convertValue(node.get("password"), Object.class);
            return performLogin(username, password);
        } catch (Exception e) {
            return ResponseEntity.status(400).body("JSON không hợp lệ.");
        }
    }

    @PostMapping("/api/challenge3/login")
    @ResponseBody
    public ResponseEntity<String> challenge3(@RequestBody JsonNode payload) {
        try {
            String username = payload.get("username").asText();
            String passwordRegex = payload.get("password").asText();
            String anchoredRegex = "^" + passwordRegex + "$";

            Query query = new Query();
            query.addCriteria(Criteria.where("username").is(username)
                    .and("password").regex(anchoredRegex)); // Dùng regex đã được neo

            List<User> users = mongoTemplate.find(query, User.class);

            if (!users.isEmpty()) {
                return ResponseEntity.ok("Đăng nhập thành công.");
            } else {
                return ResponseEntity.status(401).body("Đăng nhập thất bại.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Payload không hợp lệ (password phải là string).");
        }
    }

    private ResponseEntity<String> performLogin(String username, Object password) {
        Optional<User> user = userRepository.findUserByLogin(username, password);
        if (user.isPresent()) {
            return ResponseEntity.ok("Đăng nhập thành công với tài khoản: " + user.get().getUsername());
        }
        return ResponseEntity.status(401).body("Sai tên đăng nhập hoặc mật khẩu.");
    }
}