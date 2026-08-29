package spotify.music.match.exception;

public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {  //metgod name as exception name
        super(message);
    }

}

/*
ives meaningful exception names.
Lets GlobalExceptionHandler return the correct HTTP status (409, 404, etc.).
Makes code cleaner and easier to maintain.
 */