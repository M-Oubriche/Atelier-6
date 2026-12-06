package ma.fstt.atelier6.service;

import ma.fstt.atelier6.dto.UserDTO;
import ma.fstt.atelier6.dto.UserInput;

import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers();
    UserDTO getUserById(Long id);
    UserDTO getUserByUsername(String username);
    UserDTO createUser(UserInput input);
    UserDTO updateUser(Long id, UserInput input);
    UserDTO assignProfileToUser(Long userId, Long profileId);
    UserDTO removeProfileFromUser(Long userId, Long profileId);
    boolean deleteUser(Long id);
}
