package ma.fstt.atelier6.service;

import ma.fstt.atelier6.dto.JwtResponse;
import ma.fstt.atelier6.dto.LoginRequest;
import ma.fstt.atelier6.dto.RegisterRequest;
import ma.fstt.atelier6.dto.UserDTO;

public interface AuthService {
    JwtResponse login(LoginRequest request);
    UserDTO register(RegisterRequest request);
}
