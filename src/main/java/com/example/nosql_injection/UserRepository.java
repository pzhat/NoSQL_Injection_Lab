package com.example.nosql_injection;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    @Query("{'username': ?0, 'password': ?1}")
    Optional<User> findUserByLogin(String username, Object password);
}