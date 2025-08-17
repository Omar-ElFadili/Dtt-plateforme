package com.product.dttProcuct.controller;

import com.product.dttProcuct.dto.PersonDto;
import com.product.dttProcuct.dto.ResponseDto;
import com.product.dttProcuct.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final PersonService personService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register")
    public  ResponseEntity<ResponseDto> registerUser(@RequestBody @Valid PersonDto personDto) {
        return personService.addPerson(personDto)
                .map(person -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new ResponseDto("User registered successfully")))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ResponseDto("User registration failed")));
    }

    @GetMapping("/all")
    public ResponseEntity<PersonDto> getAllUsers() {
        Optional<List<PersonDto>> personDtoList = personService.findAll();
        return new ResponseEntity<>((PersonDto) personDtoList.get(), HttpStatus.OK);
    }

    @GetMapping("/email")
    public ResponseEntity<PersonDto> getUserByEmail(@RequestParam String email) {
        Optional<PersonDto> personDto = personService.findByEmail(email);
        return new ResponseEntity<>(personDto.get(), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto> updateUser(@PathVariable Long id, @RequestBody @Valid PersonDto personDto) {
        return personService.updatePerson(id, personDto)
                .map(updatedPerson -> ResponseEntity.ok(new ResponseDto("User updated successfully")))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ResponseDto("User not found")));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDto> deleteUser(@PathVariable Long id) {
        return personService.deletePerson(id)
                .map(deleted -> ResponseEntity.ok(new ResponseDto("User deleted successfully")))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ResponseDto("User not found")));
    }
}