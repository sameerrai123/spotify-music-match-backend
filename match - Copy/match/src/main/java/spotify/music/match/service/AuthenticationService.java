package spotify.music.match.service;

import spotify.music.match.dto.LoginRequest;
import spotify.music.match.dto.LoginResponse;
import spotify.music.match.dto.RegisterRequest;

public interface AuthenticationService {

    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

}