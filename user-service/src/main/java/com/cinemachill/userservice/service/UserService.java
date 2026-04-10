package com.cinemachill.userservice.service;

import com.cinemachill.userservice.model.User;
import com.cinemachill.userservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<String> authenticate(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
            return Optional.of(user.get().getId().toString());
        }
        return Optional.empty();
    }

    public Optional<String> register(String username, String password, String email, String phone) {
        if (userRepository.existsByUsername(username) || userRepository.existsByEmail(email)) {
            return Optional.empty();
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setPhone(phone);

        User savedUser = userRepository.save(user);
        return Optional.of(savedUser.getId().toString());
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}