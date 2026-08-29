package spotify.music.match.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class LoginResponse {

    private String token;

    @Email
    private String email;

    private String userId;

    @NotBlank
    private String displayName;

}


/*
Entity: Represents the database table/collection and is used to store data in MongoDB/MySQL.

DTO (Data Transfer Object): Represents only the data sent or received through APIs, exposing only the required fields instead of the entire entity.

 DTO (Data Transfer Object) is a simple Java class used to transfer data between the client (React/Postman) and the backend (Spring Boot).

Why do we use it?

It exposes only the required fields, not the entire database entity.
It protects sensitive data like passwords, roles, and tokens.
It separates API request/response data from your database model, making the code cleaner and easier to maintain.
 */