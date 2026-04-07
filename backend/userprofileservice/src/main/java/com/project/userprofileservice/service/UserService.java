package com.project.userprofileservice.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;

import com.project.userprofileservice.model.*;
import com.project.userprofileservice.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;
    
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    
    @Autowired
    private Gson gson;

    public User addUser(User user) {
        if (repository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        User saved = repository.save(user);

        UserDTO dto = new UserDTO();
        dto.setUserid(saved.getUserid());
        dto.setUsername(saved.getUsername());
        dto.setEmail(saved.getEmail());
        dto.setPassword(user.getPassword());
        dto.setRole(saved.getRole());
        dto.setAction("CREATE");

        kafkaTemplate.send("user-auth-topic", gson.toJson(dto));
        System.out.println("Published CREATE user to Kafka: " + saved.getUsername());

        return saved;
    }

    public User viewProfile(String username) {
        User user = repository.findByUsername(username);
        if (user == null) throw new RuntimeException("User not found");
        return user;
    }

    public User updateProfile(String username, User updated) {
        User existing = repository.findByUsername(username);
        if (existing == null) throw new RuntimeException("User not found");

        if (updated.getAddress() != null) existing.setAddress(updated.getAddress());
        if (updated.getPhone() != null) existing.setPhone(updated.getPhone());
        if (updated.getCountry() != null) existing.setCountry(updated.getCountry());
        if (updated.getAge() != null) existing.setAge(updated.getAge());
        if (updated.getRole() != null) existing.setRole(updated.getRole());

        User saved = repository.save(existing);

        UserDTO dto = new UserDTO();
        dto.setUserid(saved.getUserid());
        dto.setUsername(saved.getUsername());
        dto.setEmail(saved.getEmail());
        dto.setRole(saved.getRole());
        dto.setAction("UPDATE");

        kafkaTemplate.send("user-auth-topic", gson.toJson(dto));
        System.out.println("Published UPDATE user to Kafka: " + saved.getUsername());

        return saved;
    }

    public void deleteProfile(String username) {
        User user = repository.findByUsername(username);
        if (user == null) throw new RuntimeException("User not found");

        repository.delete(user);

        UserDTO dto = new UserDTO();
        dto.setUserid(user.getUserid());
        dto.setUsername(user.getUsername());
        dto.setAction("DELETE");

        kafkaTemplate.send("user-auth-topic", gson.toJson(dto));
        System.out.println("Published DELETE user to Kafka: " + user.getUsername());
    }

    public List<User> getAllUsers() {
        List<User> users = repository.findAll();
        if (users.isEmpty()) throw new RuntimeException("No users found");
        return users;
    }
}