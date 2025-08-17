package com.product.dttProcuct.service;

import com.product.dttProcuct.config.jwt.JwtUtil;
import com.product.dttProcuct.model.Person;
import com.product.dttProcuct.repository.PersonRepository;
import com.product.dttProcuct.enums.Role;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final PersonRepository personRepository;
    private final JwtUtil jwtUtil;
    private final HttpServletResponse response;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        try {
            log.info("Début du processus OAuth2 pour le client: {}", userRequest.getClientRegistration().getClientName());

            // Charger l'utilisateur via le service parent
            OAuth2User oAuth2User = super.loadUser(userRequest);
            Map<String, Object> attributes = oAuth2User.getAttributes();

            log.debug("Attributs OAuth2 reçus: {}", attributes);

            // Extraire les informations de l'utilisateur
            String email = (String) attributes.get("email");
            String name = (String) attributes.get("name");

            if (email == null || email.isEmpty()) {
                throw new OAuth2AuthenticationException("Email non fourni par le fournisseur OAuth2");
            }

            log.info("Tentative de traitement pour l'utilisateur avec email: {}", email);

            // Vérifier si l'utilisateur existe déjà
            Optional<Person> personOptional = personRepository.findByEmail(email);
            Person person;

            if (personOptional.isPresent()) {
                person = personOptional.get();
                log.info("Utilisateur existant trouvé: ID={}, Email={}", person.getId(), person.getEmail());
                person.setFirstName(name);
                person.setEmail(email);

                log.debug("Mise à jour du nom d'utilisateur: {}", name);
            } else {
                person = new Person();
                person.setFirstName(name);
                person.setEmail(email);
                person.setRole(Role.USER);
                person.setActive(true);
                log.info("Nouvel utilisateur créé: Email={}, Nom={}", email, name);
            }

            // Sauvegarder l'utilisateur
            Person savedPerson = personRepository.save(person);
            log.info("Utilisateur sauvegardé avec succès: ID={}", savedPerson.getId());
            //Générer JWT
            String jwt = jwtUtil.generateToken(email, person.getRole().name());

            //Ajouter le token dans la réponse HTTP (Set-Cookie ou Header)
            response.addHeader("Authorization", "Bearer " + jwt);
            log.info("JWT généré et ajouté à la réponse pour l'utilisateur: {}", email);
            // Créer les authorities basées sur le rôle
            Collection<GrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + savedPerson.getRole().name())
            );
            return oAuth2User;
        } catch (Exception e) {
            log.error("Erreur lors du traitement OAuth2: {}", e.getMessage(), e);
            throw new OAuth2AuthenticationException("Erreur lors du traitement de l'utilisateur OAuth2");
        }
    }
}