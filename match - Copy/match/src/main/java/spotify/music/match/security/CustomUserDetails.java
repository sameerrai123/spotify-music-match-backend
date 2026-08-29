package spotify.music.match.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import spotify.music.match.entity.User;

import java.util.Collection;
import java.util.Collections;

// imp == this class is used to only convert user entity in to userdetails

/*
.
implements UserDetails

Means:

We are telling Spring Security:

"This class represents one authenticated user."

Spring only understands classes implementing UserDetails.
 */
public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        // We are not implementing Roles yet.
        return Collections.emptyList();
    }

    @Override
    public String getPassword() {

        return user.getPassword();
    }

    @Override
    public String getUsername() {

        // Spring Security will use email as username.
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {

        return true;
    }

    @Override
    public boolean isAccountNonLocked() {

        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {

        return true;
    }

    @Override
    public boolean isEnabled() {

        return true;
    }

    public User getUser() {
        return user;
    }
}






/*
Spring Security doesn't understand your User entity.

It only understands objects that implement:

UserDetails

So we need an adapter.

Think of it like this:

Our User Entity
        │
        ▼
CustomUserDetails
        │
implements
        ▼
Spring Security UserDetails
Why can't Spring use our User directly?

Your User looks like:

User

id

displayName

email

password

Spring expects methods like:

getUsername()

getPassword()

getAuthorities()

isAccountNonExpired()

isEnabled()

Your entity doesn't have these methods.
so we create detauils
 */