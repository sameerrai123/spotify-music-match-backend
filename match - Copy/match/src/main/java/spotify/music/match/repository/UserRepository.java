package spotify.music.match.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import spotify.music.match.entity.User;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
//enity type  is passed here is entity type which repository manged  e.g here User , string is passed as this repository manges User entity
// User = Entity(class) managed by this repository
// String = Data type of the @Id field in the User entity

    Optional<User> findBySpotifyId(String spotifyId);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsBySpotifyId(String spotifyId);

    java.util.List<User> findByDisplayNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String displayNameQuery, String emailQuery);
}



/*
Optional<User> findByEmail(String email);

but never implemented it.

Spring Boot scans all interfaces extending MongoRepository and creates the implementation automatically at runtime using method-name parsing and proxy generation.

It effectively generates logic equivalent to:

db.users.find({ email: "abc@gmail.com" })

You only declare the method; Spring provides the implementation.
 */


/*
Why interface and not class?  interface me method without body hote hia
also spring khud query create karts hai we just declare

Because Spring Data MongoDB generates the implementation at runtime.

You write:

public interface UserRepository extends MongoRepository<User, String> {
}

Spring automatically creates something like:

class UserRepositoryImpl implements UserRepository {
    // save()
    // findById()
    // delete()
    // findAll()
}

You never have to write it yourself.
 */