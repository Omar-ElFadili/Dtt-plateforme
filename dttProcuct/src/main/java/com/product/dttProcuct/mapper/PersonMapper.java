package com.product.dttProcuct.mapper;

import com.product.dttProcuct.dto.PersonDto;
import com.product.dttProcuct.model.Person;
import org.springframework.stereotype.Component;

@Component
public class PersonMapper {

    public static PersonDto toDto(Person person) {
        if (person == null) return null;

        return PersonDto.builder()
                .id(person.getId())
                .firstName(person.getFirstName())
                .lastName(person.getLastName())
                .email(person.getEmail())
                .phoneNumber(person.getPhoneNumber())
                .address(person.getAddress())
                .city(person.getCity())
                .country(person.getCountry())
                .isActive(person.isActive())
                .role(person.getRole())
                .build();
    }

    public static Person toEntity(PersonDto dto) {
        if (dto == null) return null;

        Person person = new Person();
        person.setId(dto.getId());
        person.setFirstName(dto.getFirstName());
        person.setLastName(dto.getLastName());
        person.setEmail(dto.getEmail());
        person.setPhoneNumber(dto.getPhoneNumber());
        person.setAddress(dto.getAddress());
        person.setCity(dto.getCity());
        person.setCountry(dto.getCountry());
        person.setActive(dto.isActive());
        person.setRole(dto.getRole());
        return person;
    }
}
