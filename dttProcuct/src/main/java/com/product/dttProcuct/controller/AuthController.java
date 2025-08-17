
package com.product.dttProcuct.controller;

import com.product.dttProcuct.config.jwt.JwtUtil;
import com.product.dttProcuct.model.Person;
import com.product.dttProcuct.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;
    private final PersonRepository personRepository;

    @GetMapping("/me")
    public AuthResponse getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OAuth2User)) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        Optional<Person> personOptional = personRepository.findByEmail(email);
        if (personOptional.isEmpty()) {
            throw new RuntimeException("Utilisateur non trouvé");
        }

        Person person = personOptional.get();

        String token = jwtUtil.generateToken(person.getEmail(), person.getRole().name());

        return new AuthResponse(person.getFirstName()+" "+person.getLastName(), person.getEmail(), token);
    }

    record AuthResponse(String username, String email, String token) {}
}