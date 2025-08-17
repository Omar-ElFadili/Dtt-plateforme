package com.product.dttProcuct.dto;


import com.product.dttProcuct.enums.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PersonDto {

    private Long id;
    @NotBlank(message = "firstname cannot be blank")
    private String firstName;
    @NotBlank(message = "lastname cannot be blank")
    private String lastName;
    @NotBlank(message = "Password cannot be blank")
    private String email;
    @NotBlank(message = "Email cannot be blank")
    private String phoneNumber;
    private String address;
    private String city;
    private String country;
    private boolean isActive;
    @NotNull(message = "Role cannot be empty")
    @Enumerated(EnumType.STRING)
    private Role role;

}