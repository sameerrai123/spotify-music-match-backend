
//frontend sends dto but we stored entity in db so convert dto in entity and when return we convert back entiity into dto

package spotify.music.match.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.LoginRequest;
import spotify.music.match.dto.LoginResponse;
import spotify.music.match.dto.RegisterRequest;
import spotify.music.match.entity.User;
import spotify.music.match.exception.UserAlreadyExistsException;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.security.JwtUtil;
import spotify.music.match.service.AuthenticationService;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException(
                    "Email already registered."
            );
        }

        //creating user entitiy bcoz only entity stored in mongodb not dto
        User user = User.builder()
                .displayName(request.getDisplayName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(user);

    }

    @Override
    public LoginResponse login(LoginRequest request) {
        //spring generates new jwt on every request

//springs return authentication object after authentictaion

        Authentication authentication =
                authenticationManager.authenticate(

                        new UsernamePasswordAuthenticationToken(   //conatiner for containg email and password
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        /*
        Why return Authentication?

Because later we'll do:

String token = jwtUtil.generateToken(authentication);

Then:

return LoginResponse.builder()
        .token(token)
        .build();

But JwtUtil doesn't exist yet, so we can't complete those lines.
         */


        String token =
                jwtUtil.generateToken(authentication);

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .displayName(user.getDisplayName())
                .email(user.getEmail())
                .build();

    }
}

/*
After authentication we already have

Authentication authentication

Why again:

userRepository.findByEmail(...)
Answer

The Authentication object only guarantees:

authenticated user
username (email)
authorities

Our LoginResponse also needs:

userId

displayName

email

token

Authentication does not directly contain all of these in a convenient way.
 */


/*
AuthenticationManager
        │
        ▼
DaoAuthenticationProvider
        │
        ▼
CustomUserDetailsService
        │
        ▼
findByEmail()
        │
        ▼
MongoDB
        │
        ▼
User
        │
        ▼
CustomUserDetails
        │
        ▼
PasswordEncoder.matches()
        │
        ▼

authentication succesffull
    |


Authentication Object  9conatians(A(Logged-in user
Authorities (roles)
Authentication status)


↓

(Next)
JwtUtil.generateToken()

↓

UserRepository.findByEmail()

|
^

LoginResponse
 */