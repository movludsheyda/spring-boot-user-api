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

    //
    public List<UserResponseDTO> getAllUsers() { // men bunun adini getAllUsersForDTOResponse etmek isteyirem ki qarisiqliq olmasin

        List<User>users = userRepository.findAll(); // repository-den entity ucun userler listini aliriq

        List<UserResponseDTO> usersRepsonseDTO = new ArrayList<>(); // bos responseDTO list yaradiriq

        for (User u: users){ // u deyisenine bir bir userleri elave edirik
            usersRepsonseDTO.add(convertToDTO(u)); // u deyisenindeki useri gonderirik dto-a ceviririk ve sonra DTO liste elave edirik
        }
        return usersRepsonseDTO;
    }

    //2----------------------------------------
    public User getUserById(Long id) { // entity qaytaran (daxili istifadə üçün) // bunu silmeye ehtiyac yoxdu? Xeyr
        // Bu methodu getUserDTOById, updateUser və deleteUser daxildə istifadə edir. Update etmək üçün entity lazımdır, çünki DTO-nu save etmək olmur.
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User tapılmadı: " + id));
    } // diqqet entity typle object get edende exception ola biler, amma dto type object get edende olmur. niye??
      // Əslində ikisində də olur. getUserDTOById içəridə getUserById-ni çağırır, exception da oradan yuxarı ötürülür.
    // Exception-u yalnız bir yerdə yazırıq, təkrarlamırıq.

    public UserResponseDTO getUserDTOById(Long id) { // DTO qaytaran (client üçün). // bunu da getUserByIdForDTOResponse etmek olarmi
        User user = getUserById(id); // birinci data baseden entity object tapiriq
        return convertToDTO(user);  // sonra onu dto convert edib return edirik
    }

    //3----------------------------------------

    public UserResponseDTO createUser (UserRequestDTO userRequest){

        User user = new User();
        applyRequest(user, userRequest);
        return convertToDTO(userRepository.save(user));
    }

    //4----------------------------------------
    public UserResponseDTO updateUser(Long id, UserRequestDTO userRequest) {
        User existing = getUserById(id);          // tapılmasa exception atır
        applyRequest(existing, userRequest);
        return convertToDTO(userRepository.save(existing));
    }

    //4----------------------------------------
    public void deleteUser(Long id) {
        getUserById(id);
        userRepository.deleteById(id);
    }


    public UserResponseDTO convertToDTO(User user) {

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
