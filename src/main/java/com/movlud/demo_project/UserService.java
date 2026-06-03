package com.movlud.demo_project;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService { // metbex - bezen anbardan(repository) melumat isteyir

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) { // Dependency Injection
        this.userRepository = userRepository;
    }
//==========================================================


    //1----------------------------------------
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    //2----------------------------------------
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User tapılmadı: " + id));
    }

    //3----------------------------------------
    public User createUser(User user) {
        return userRepository.save(user);
    }

    //4----------------------------------------
    public User updateUser(Long id, User updatedUser) {
        User existing = getUserById(id);          // tapılmasa exception atır
        existing.setName(updatedUser.getName());
        existing.setEmail(updatedUser.getEmail());
        return existing;
    }

    //4----------------------------------------
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
