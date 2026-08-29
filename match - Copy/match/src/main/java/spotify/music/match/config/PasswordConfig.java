package spotify.music.match.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean   //we have created bean of passwordencoder so have to use directly autowired with paswrod encoder no need to autowired this class in other class
    //@Autowired
    //private PasswordEncoder passwordencoder();  //like this in other class bcoz we have created this methode beam direclty not class
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();

    }

}



/*

Option 1 (Small Projects) ✅
SecurityConfig
    ├── PasswordEncoder Bean
    ├── SecurityFilterChain
    ├── AuthenticationManager
    └── AuthenticationProvider

Everything is in one file.

Good for small projects.

Option 2 (Production Projects) ⭐
config
│
├── SecurityConfig
│      ├── SecurityFilterChain
│      ├── AuthenticationManager
│      └── AuthenticationProvider
│
├── PasswordConfig
│      └── PasswordEncoder Bean
│
└── CorsConfig  (cores related)

Each config class has one responsibility.
 */
