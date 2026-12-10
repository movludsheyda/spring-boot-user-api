package com.movlud.demo_project;

import com.movlud.demo_project.dto.UserRequestDTO;
import com.movlud.demo_project.dto.UserResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service // Mətbəx: əsl iş buradadır (bax NOTES.md → 1)

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) { // Dependency Injection: Spring repository-ni özü verir (bax NOTES.md → 2)
        this.userRepository = userRepository;
    }
//==========================================================

    //1----------------------------------------

    public List<UserResponseDTO> getAllUsers() { // public metodlar DTO qaytarır

        List<User>users = userRepository.findAll();

        List<UserResponseDTO> usersRepsonseDTO = new ArrayList<>();

        for (User u: users){
            usersRepsonseDTO.add(convertToDTO(u));
        }
        return usersRepsonseDTO;
    }

    //2----------------------------------------
    public UserResponseDTO getUserById(Long id) {
        User user = findUserOrThrow(id);
        return convertToDTO(user);
    }

    //3----------------------------------------

    public UserResponseDTO createUser (UserRequestDTO userRequest){
        User user = new User();
        applyRequest(user, userRequest);
        return convertToDTO(userRepository.save(user));
    }

    //4----------------------------------------
    public UserResponseDTO updateUser(Long id, UserRequestDTO userRequest) {
        User existing = findUserOrThrow(id);
        applyRequest(existing, userRequest);
        return convertToDTO(userRepository.save(existing));
    }

    //5----------------------------------------
    public void deleteUser(Long id) {
        findUserOrThrow(id);
        userRepository.deleteById(id);
    }

    //=========== private köməkçi metodlar (yalnız bu class daxilində) ===========

    private User findUserOrThrow(Long id) { // entity qaytarır; exception yalnız burada yazılır (bax NOTES.md → 5)
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User tapılmadı: " + id));
    }

    private UserResponseDTO convertToDTO(User user) {

        UserResponseDTO userDto = new UserResponseDTO();

        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());

        return userDto;
    }

    private void applyRequest(User user, UserRequestDTO request) { // RequestDTO → Entity
        user.setName(request.getName());
        user.setEmail(request.getEmail());
    }
}
