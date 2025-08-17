package com.product.dttProcuct.mapper;

import com.product.dttProcuct.dto.CommandDto;
import com.product.dttProcuct.model.Command;
import com.product.dttProcuct.model.Person;
import com.product.dttProcuct.model.Product;
import com.product.dttProcuct.repository.PersonRepository;
import com.product.dttProcuct.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CommandMapper {

    private final ProductRepository productRepository;
    private final PersonRepository personRepository;

    // Convertir entity -> DTO
    public CommandDto toDto(Command command) {
        if (command == null) {
            return null;
        }
        CommandDto dto = new CommandDto();
        dto.setId(command.getId());
        dto.setStatus(command.getStatus());
        dto.setCreatedAt(command.getCreatedAt());
        dto.setPersonId(command.getPerson() != null ? command.getPerson().getId() : null);

        if (command.getProducts() != null) {
            List<Long> productIds = command.getProducts().stream()
                    .map(Product::getId)
                    .collect(Collectors.toList());
            dto.setProductIds(productIds);
        }
        return dto;
    }

    // Convertir DTO -> entity
    public Command toEntity(CommandDto dto) {
        if (dto == null) {
            return null;
        }
        Command command = new Command();
        command.setId(dto.getId());
        command.setStatus(dto.getStatus());
        command.setCreatedAt(dto.getCreatedAt());

        if (dto.getPersonId() != null) {
            Person person = personRepository.findById(dto.getPersonId())
                    .orElseThrow(() -> new IllegalArgumentException("Person not found with id: " + dto.getPersonId()));
            command.setPerson(person);
        }

        if (dto.getProductIds() != null) {
            List<Product> products = dto.getProductIds().stream()
                    .map(id -> productRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id)))
                    .collect(Collectors.toList());
            command.setProducts(products);
        }

        return command;
    }
}
