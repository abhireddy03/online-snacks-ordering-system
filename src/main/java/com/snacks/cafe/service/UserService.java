package com.snacks.cafe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.snacks.cafe.entity.User;
import com.snacks.cafe.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public String register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            return "Email already registered";
        }
        userRepository.save(user);
        return "OK";
    }

    public User login(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(u -> u.getPassword().equals(password))
                .orElse(null);
    }
}