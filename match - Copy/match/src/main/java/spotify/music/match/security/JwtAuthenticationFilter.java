package spotify.music.match.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    /* // Actually, in production we usually skip the JWT filter for /login and /register ,, add below code before dofilterinternal


    if (request.getServletPath().startsWith("/api/auth")) {

        filterChain.doFilter(request, response); //move reponse to next filter , skip cyurrent filter
        return;
    }
    */

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return; //same reason as below of token not valid touse return here

        }

        String token = authHeader.substring(7);

        if (!jwtUtil.isTokenValid(token)) {

            filterChain.doFilter(request, response);
            return;  //if token invalid securitycontext will not execute
            //that context will not save authenticated user and when inside securitycofig authentication checks is there any authenticated user
            //but as it not execute there is no auth user so it will show unauthorized

        }

        String email = jwtUtil.extractEmail(token);

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(email);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource()
                        .buildDetails(request)
        );

        SecurityContextHolder
                .getContext()
                .setAuthentication(authentication);

        filterChain.doFilter(request, response);

    }

}


/*
why load user detials again after authentication

Because the JWT only contains the user's identity (e.g., email), not the complete user object. and spring security needs userdetails obvject

jwtUtil.extractEmail(token) gives only the email.
userDetailsService.loadUserByUsername(email) loads the latest user details from MongoDB.
Spring Security needs a UserDetails object (password, authorities, account status), not just an email.
This also ensures any recent changes (disabled account, new roles, etc.) are reflected immediately.
 */


/*
This is the class that runs before every protected request.
(internet -> spring security -> jwt filter(check valid then move foreard if not no caccess) -> controller)

Without this filter, every request after login would be treated as an anonymous user.
//Imp == > spring security context holder stores all the security related configs
GET /api/match/recommendations

↓

JWT Filter

↓

Extract Token

↓

Validate Token

↓

Load User

↓
(store authentication in ecurity context)
Spring Security Context (save user(auth) here after valid token that user is authenticated)

↓

Controller
 */


/*
Perfect. Now that the dependency is working, let's finish login() first, then we'll build the JWT filter.

Step 1: Update LoginResponse

Make sure your DTO looks something like this:

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private String token;

    private String userId;

    private String displayName;

    private String email;

}
Step 2: Complete login()

Replace your current method with:

@Override
public LoginResponse login(LoginRequest request) {

    Authentication authentication =
            authenticationManager.authenticate(

                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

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
Let's understand why we query the database again

Many people ask this.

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

So for now we query once more.

Production optimization (we'll do later)

Later, instead of querying MongoDB again, we'll do:

CustomUserDetails customUser =
        (CustomUserDetails) authentication.getPrincipal();

Then

User user = customUser.getUser();

No second database query.

But our CustomUserDetails currently doesn't expose getUser(), so we'll improve that later.

Current Login Flow
LoginRequest

↓

AuthenticationManager.authenticate()

↓

CustomUserDetailsService

↓

MongoDB

↓

Password Verified

↓

Authentication Object

↓

JwtUtil.generateToken()

↓

UserRepository.findByEmail()

↓

LoginResponse

↓

Frontend
Next Step (Very Important)

Now we have:

✅ Registration
✅ Login
✅ JWT Generation

The next class is:

JwtAuthenticationFilter

This is the class that runs before every protected request.

Example:

GET /api/match/recommendations

↓

JWT Filter

↓

Extract Token

↓

Validate Token

↓

Load User

↓

Spring Security Context

↓

Controller

This filter is what makes JWT authentication work for all your secured APIs. It's the next major piece to build.

now code

Perfect. Now we are creating the heart of JWT authentication.

This is probably the most important class after SecurityConfig.

What is JwtAuthenticationFilter?

Every request after login comes like this:

GET /api/match/recommendations
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...

Before your controller runs, Spring Security executes the filter.

The filter checks:

Token exists?

↓

Valid?

↓

Extract Email

↓

Load User

↓

Store Authentication in SecurityContext

↓

Continue Request

Without this filter, every request after login would be treated as an anonymous user.

Package
spotify.music.match.security

Create

JwtAuthenticationFilter.java
Code
package spotify.music.match.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;

        }

        String token = authHeader.substring(7);

        if (!jwtUtil.isTokenValid(token)) {

            filterChain.doFilter(request, response);
            return;

        }

        String email = jwtUtil.extractEmail(token);

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(email);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource()
                        .buildDetails(request)
        );

        SecurityContextHolder
                .getContext()
                .setAuthentication(authentication);

        filterChain.doFilter(request, response);

    }

}
Now understand the complete flow

Suppose frontend sends:

GET /api/match/recommendations

Authorization:
Bearer eyJhbGciOiJIUzI1NiJ9.....
Step 1
request.getHeader("Authorization");

Reads

Bearer eyJhbGci...
Step 2
authHeader.substring(7);

Removes

Bearer

Remaining

eyJhbGciOiJIUzI1Ni...
Step 3
jwtUtil.isTokenValid(token)

Checks

Expired?
Signature?
Modified?
Step 4
extractEmail(token)

Gets

sameer@gmail.com
Step 5
loadUserByUsername(email)

Calls

CustomUserDetailsService

↓

MongoDB

↓

User
Step 6

Create Authentication object

UsernamePasswordAuthenticationToken

Notice

Password =

null

Why?

Because

JWT already proved the user is authenticated.

No need to check password again.

Step 7
SecurityContextHolder

Stores authentication.

Now anywhere

Authentication auth =
SecurityContextHolder
.getContext()
.getAuthentication();

returns current logged-in user.

Current Request Flow
Frontend

↓

Authorization Header

↓

JwtAuthenticationFilter

↓

JwtUtil

↓

CustomUserDetailsService

↓

MongoDB

↓

SecurityContext

↓

Controller

↓

Service

↓

Response
🚨 One Last Step

Now SecurityConfig must be updated.

Currently it has:

.authenticationProvider(authenticationProvider())

We now need to add:

.addFilterBefore(
        jwtAuthenticationFilter,
        UsernamePasswordAuthenticationFilter.class
)

This tells Spring:

Run my JWT filter before Spring's default username/password authentication filter.

That is the final step to complete the JWT authentication pipeline.

 filterChain.doFilter(requ est, response);
 */