package com.movlud.demo_project;


                                    // OFISIANT
                                    // Controller HTTP qati (SQL yoxdur)

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController // -> bu class HTTP sorğularına cavab verəcək
@RequestMapping("/users") // bu controller-in əsas URL-i /"users" olacaq     // base path


public class UserController {
    private final UserService userService; // -> controller service-i istifadə edecek

    public UserController(UserService userService) {
        this.userService = userService;
    } // -> Spring UserService obyektini controller-ə verəcək

    //===========================================================

    @GetMapping
    public List<User> getAll() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) { // extracts value from the URL /users/5 - 5 is path variable
        return userService.getUserById(id);
    }

    @PostMapping
    public User create(@RequestBody User user) {  // @RequestBody+Jackson library:
                                                  // HTTP request-le gelen JSON data-ni("Ali") >>>
                                                  // Java object-e (burada User obj) convert edir
        return userService.createUser(user);
    }
//--------------------------------------------------------------
    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody User user) { // value ve jason data
        return userService.updateUser(id, user);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}