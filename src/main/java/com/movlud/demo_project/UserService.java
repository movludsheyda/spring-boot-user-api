package com.movlud.demo_project;


                                   // METBEX - esl is burdadir - metodlari istifade edir
                                   // Service SQL-i Reposiytory vasitesile cagirir (metbexe anbar lazimdir)

import com.movlud.demo_project.dto.UserResponseDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service // bunu yazanda spring menim yerime bir obyekt - bean yaradir, idare edir


public class UserService { // metbex - bezen anbardan(repository) melumat isteyir
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository) { // "Dependency Injection" - (new userRepository yazmaq evezine ->
                                                        // konstruktorda parametr kimi isteyirik ve Spring onu ozu getirib verir
                                                        // metbex ozu ucun anbar tikmir(new etmir) Restoran rehberliyi(spring) hazir anbari ona verir

                                                        // benefits = loose coupling - "IoC(inversion of Control"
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
        existing.setEmail(updatedUser.getEmail()); // user ucun name, mail
        return existing;
    }

    //4----------------------------------------
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }


    public UserResponseDTO convertToDTO(User user) {

        UserResponseDTO userDto = new UserResponseDTO();

        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());

        return userDto;
    }
}
