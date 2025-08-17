package com.product.dttProcuct.service;

import com.product.dttProcuct.dto.PersonDto;
import com.product.dttProcuct.exception.ResourceNotFoundException;
import com.product.dttProcuct.mapper.PersonMapper;
import com.product.dttProcuct.model.Person;
import com.product.dttProcuct.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PersonService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    public Optional<PersonDto> addPerson(PersonDto dto) {
        log.info("Tentative d'enregistrement de l'utilisateur: {}", dto.getEmail());

        // Vérifier si email déjà utilisé
        if (personRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new DataIntegrityViolationException("Email déjà utilisé: " + dto.getEmail());
        }

        Person person = personMapper.toEntity(dto);
        Person saved = personRepository.save(person);
        log.info("Utilisateur enregistré avec succès: {}", saved.getId());

        return Optional.of(personMapper.toDto(saved));
    }

    public Optional<List<PersonDto>> findAll() {
        log.debug("Récupération de tous les utilisateurs");
        List<PersonDto> users = personRepository.findAll()
                .stream()
                .map(PersonMapper::toDto)
                .collect(Collectors.toList());
        return Optional.of(users);
    }

    public Optional<PersonDto> findByEmail(String email) {
        log.debug("Recherche utilisateur par email: {}", email);
        Person person = personRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec email: " + email));
        return Optional.of(personMapper.toDto(person));
    }

    public Optional<PersonDto> updatePerson(Long id, PersonDto dto) {
        log.info("Mise à jour de l'utilisateur ID: {}", id);

        Person existing = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec ID: " + id));

        // Mise à jour des champs
        existing.setFirstName(dto.getFirstName());
        existing.setLastName(dto.getLastName());
        existing.setEmail(dto.getEmail());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setAddress(dto.getAddress());
        existing.setCity(dto.getCity());
        existing.setCountry(dto.getCountry());
        existing.setActive(dto.isActive());
        existing.setRole(dto.getRole());

        Person updated = personRepository.save(existing);
        return Optional.of(personMapper.toDto(updated));
    }

    public Optional<Boolean> deletePerson(Long id) {
        log.warn("Suppression de l'utilisateur ID: {}", id);

        if (!personRepository.existsById(id)) {
            throw new ResourceNotFoundException("Utilisateur non trouvé avec ID: " + id);
        }

        personRepository.deleteById(id);
        return Optional.of(true);
    }
}
