package com.movlud.demo_project;

import com.movlud.demo_project.dto.UserRequestDTO;
import com.movlud.demo_project.dto.UserResponseDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController // Ofisiant: HTTP qatı, SQL yoxdur (bax NOTES.md → 1)
@RequestMapping("/users") // base path


public class UserController {

    private final UserService userService;

    public UserController(UserService userService) { // Spring UserService obyektini özü verir
        this.userService = userService;
    }

    //===========================================================

    //1----------------------------------------

    @GetMapping     // GET /users
    public List<UserResponseDTO> getAll() {
        return userService.getAllUsers(); // client-ə entity yox, DTO gedir
    }

    @GetMapping("/{id}")
    public UserResponseDTO getById(@PathVariable Long id) { // /users/5 → id = 5
        return userService.getUserById(id);
    }

    @PostMapping
    public UserResponseDTO create(@RequestBody @Valid UserRequestDTO request) { // @RequestBody: JSON → Java obyekti (Jackson)
        return userService.createUser(request);
    }
//--------------------------------------------------------------
    @PutMapping("/{id}")
    public UserResponseDTO update(@PathVariable Long id, @Valid @RequestBody UserRequestDTO request) { // id URL-dən, data body-dən
        return userService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
