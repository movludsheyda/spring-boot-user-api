package com.movlud.demo_project;


                                   // METBEX - esl is burdadir - metodlari istifade edir
                                   // Service SQL-i Reposiytory vasitesile cagirir (metbexe anbar lazimdir)

import com.movlud.demo_project.dto.UserRequestDTO;
import com.movlud.demo_project.dto.UserResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

    // public methodlar DTO ucundur
    public List<UserResponseDTO> getAllUsers() { // client-a DTO informasi gondermek isteyirik, data base yox // Bax controllere

        List<User>users = userRepository.findAll(); // repository-den entity ucun userler listini aliriq

        List<UserResponseDTO> usersRepsonseDTO = new ArrayList<>(); // bos responseDTO list yaradiriq

        for (User u: users){ // u deyisenine bir bir userleri elave edirik
            usersRepsonseDTO.add(convertToDTO(u)); // u deyisenindeki useri gonderirik dto-a ceviririk ve sonra DTO liste elave edirik
        }
        return usersRepsonseDTO;
    }

    //2----------------------------------------
    public UserResponseDTO getUserById(Long id) { // DTO qaytaran (client üçün). Əvvəlki adı: getUserDTOById
        User user = findUserOrThrow(id); // birinci data baseden entity object tapiriq
        return convertToDTO(user);  // sonra onu dto convert edib return edirik
    }

    //3----------------------------------------

    public UserResponseDTO createUser (UserRequestDTO userRequest){

        // create / update ucun entity(user-in ozu) lazimdir, DTO-nu save etmek olmur - bax save hisseye
        User user = new User();

        applyRequest(user, userRequest);
        return convertToDTO(userRepository.save(user));
    }

    //4----------------------------------------
    public UserResponseDTO updateUser(Long id, UserRequestDTO userRequest) {

        // create / update ucun entity(existing-in ozu) lazimdir, DTO-nu save etmek olmur
        User existing = findUserOrThrow(id);      // tapılmasa exception atır

        applyRequest(existing, userRequest);
        return convertToDTO(userRepository.save(existing)); // create / update ucun entity(exisiting objecti) lazimdir, DTO-nu save etmek olmur
    }

    //4----------------------------------------
    public void deleteUser(Long id) {
        findUserOrThrow(id);
        userRepository.deleteById(id);
    }



    //============================================================================
    //=========== private köməkçi metodlar (yalnız bu class daxilində) ===========

    private User findUserOrThrow(Long id) { // entity qaytaran (daxili istifadə üçün). Əvvəlki adı: public getUserById
        // getUserById, updateUser və deleteUser bunu daxildə istifadə edir. Update etmək üçün entity lazımdır, çünki DTO-nu save etmək olmur.
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User tapılmadı: " + id));
    } // Exception həm entity, həm DTO metodunda olur: getUserById içəridə findUserOrThrow-u çağırır, exception oradan yuxarı ötürülür.
    // Exception-u yalnız bir yerdə yazırıq, təkrarlamırıq.


    private UserResponseDTO convertToDTO(User user) {

        UserResponseDTO userDto = new UserResponseDTO();

        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());

        return userDto;
    }

    private void applyRequest(User user, UserRequestDTO request) {
        user.setName(request.getName());
        user.setEmail(request.getEmail());
    }
}
