package spotify.music.match.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.LoginRequest;
import spotify.music.match.dto.LoginResponse;
import spotify.music.match.dto.RegisterRequest;
import spotify.music.match.service.AuthenticationService;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationService authenticationService; // we autowired interface so whatever class implements it will automaticlly being injected here
//@Valid tells Spring:
//
//Validate the DTO before calling the controller/service.
    @PostMapping("/register")
    public ResponseEntity<String> register(
           @Valid @RequestBody RegisterRequest request
    ) {

        authenticationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User Registered Successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        LoginResponse response =
                authenticationService.login(request);

        return ResponseEntity.ok(response);
    }

    /*
    Request

↓

DTO

↓

@Valid

↓

Valid?  (like email satisfies email type or not password min length satisfy or not , etc

↓

YES → Controller

NO → Exception

↓

GlobalExceptionHandler

↓

400 Bad Request
     */
}


/*
Why use validation?

Without validation:

Controller

↓

Service

↓

MongoDB

↓

Oops... email was empty.

With validation:

Controller

↓

@Valid

↓

Reject immediately

↓

400 Bad Request
 */