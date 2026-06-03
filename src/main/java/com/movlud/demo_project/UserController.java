package com.movlud.demo_project;

// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")

public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping                              // GET /users
    public List<User> getAll() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")                     // GET /users/5
    public User getById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PostMapping                             // POST /users
    public User create(@RequestBody User user) {
        return userService.createUser(user);
    }

    @PutMapping("/{id}")                     // PUT /users/5
    public User update(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

    @DeleteMapping("/{id}")                  // DELETE /users/5
    public void delete(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}