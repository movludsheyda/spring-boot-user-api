package com.movlud.demo_project;


                                    // OFISIANT
                                    // Controller HTTP qati (SQL yoxdur)

import com.movlud.demo_project.dto.UserRequestDTO;
import com.movlud.demo_project.dto.UserResponseDTO;
import jakarta.validation.Valid;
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

    @GetMapping     // Get / users
    public List<UserResponseDTO> getAll() { // client-a DTO informasi gondermek isteyirik, data base yox
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public UserResponseDTO getById(@PathVariable Long id) { // extracts value from the URL /users/5 - 5 is path variable
        return userService.getUserDTOById(id); // niye yuxaridaki getAll users() isleyir , amma burda getUserById(id) islemir??
    }
    /*Tiplər uyğun gəlmir:

getAllUsers() artıq List<UserResponseDTO> qaytarır ✅
getUserById() isə User (entity) qaytarır ❌, controller metodu isə UserResponseDTO gözləyir.

Ona görə controller DTO qaytaran getUserDTOById-ni çağırır.

     */

    @PostMapping
    public UserResponseDTO create(@RequestBody @Valid UserRequestDTO request) {  // @RequestBody+Jackson library:
                                                  // HTTP request-le gelen JSON data-ni("Ali") >>>
                                                  // Java object-e (burada User obj) convert edir
        return userService.createUser(request); // niye xeta verir??
    }
//--------------------------------------------------------------
    @PutMapping("/{id}")
    public UserResponseDTO update(@PathVariable Long id, @Valid @RequestBody UserRequestDTO request) { // value ve jason data
        return userService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}