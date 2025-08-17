package com.product.dttProcuct.service;

import com.product.dttProcuct.dto.CommandDto;
import com.product.dttProcuct.enums.CommandStatus;
import com.product.dttProcuct.exception.CommandNotFoundException;
import com.product.dttProcuct.mapper.CommandMapper;
import com.product.dttProcuct.model.Command;
import com.product.dttProcuct.model.Person;
import com.product.dttProcuct.model.Product;
import com.product.dttProcuct.repository.CommandRepository;
import com.product.dttProcuct.repository.PersonRepository;
import com.product.dttProcuct.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommandService {

    private final CommandRepository commandRepository;
    private final ProductRepository productRepository;
    private final PersonRepository personRepository;
    private final CommandMapper commandMapper;

    public Optional<CommandDto> createCommand(CommandDto dto, String userEmail) {
        Optional<Person> personOpt = personRepository.findByEmail(userEmail);
        if (personOpt.isEmpty()) return Optional.empty();

        List<Product> products = productRepository.findAllById(dto.getProductIds());
        if (products.isEmpty()) return Optional.empty();

        Command command = new Command();
        command.setPerson(personOpt.get());
        command.setStatus(CommandStatus.PENDING);
        command.setCreatedAt(LocalDateTime.now());
        command.setProducts(products);

        Command saved = commandRepository.save(command);
        return Optional.of(commandMapper.toDto(saved));
    }

    public Optional<CommandDto> getCommandById(Long id) throws CommandNotFoundException {
        Command command = commandRepository.findById(id).orElse(null);
        if (command != null) {
            return Optional.of(commandMapper.toDto(command));
        }
        else {
            throw new CommandNotFoundException("Command not found with id: " + id);
        }
    }

    public List<CommandDto> getAllCommands(int page, int size) {
        return commandRepository.findAll(PageRequest.of(page, size))
                .stream()
                .map(commandMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<CommandDto> getCommandsByUserEmail(String userEmail, int page, int size) {
        Optional<Person> personOpt = personRepository.findByEmail(userEmail);
        if (personOpt.isEmpty()) return List.of();

        return commandRepository.findByPerson(
                        personOpt.get(), (Pageable) PageRequest.of(page, size)
                ).stream()
                .map(commandMapper::toDto)
                .collect(Collectors.toList());
    }

    public Optional<CommandDto> updateCommandStatus(Long id, CommandStatus status) throws CommandNotFoundException {
        Command command = commandRepository.findById(id).orElse(null);
        if (command == null) {
            throw new CommandNotFoundException("Command not found with id: " + id);
        }

        command.setStatus(status);
        Command updatedCommand = commandRepository.save(command);
        return Optional.of(commandMapper.toDto(updatedCommand));
    }

    public void deleteCommand(Long id) throws CommandNotFoundException {
        Command command = commandRepository.findById(id).orElse(null);
        if (command == null) {
            throw new CommandNotFoundException("Command not found with id: " + id);
        }
        commandRepository.delete(command);
    }

    public List<CommandDto> getCommandsByStatus(CommandStatus status, int page, int size) {
        return commandRepository.findByStatus(status, (Pageable) PageRequest.of(page, size)).stream()
                .map(commandMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<CommandDto> updateCommandProducts(Long id, List<Long> productIds) throws CommandNotFoundException {
        Command command = commandRepository.findById(id).orElse(null);
        if (command == null) {
            throw new CommandNotFoundException("Command not found with id: " + id);
        }

        List<Product> products = productRepository.findAllById(productIds);
        if (products.isEmpty()) {
            throw new IllegalArgumentException("No products found for the provided IDs");
        }

        command.setProducts(products);
        Command updatedCommand = commandRepository.save(command);
        return updatedCommand.getProducts().stream()
                .map(product -> commandMapper.toDto(updatedCommand))
                .collect(Collectors.toList());
    }

    public Double calculateTotalPrice(Long id) throws CommandNotFoundException {
        Command command = commandRepository.findById(id).orElse(null);
        if (command == null) {
            throw new CommandNotFoundException("Command not found with id: " + id);
        }

        double total = 0f;
        for (Product product : command.getProducts()) {
            double price = product.getPrice();
            total = Double.sum(total, price);
        }
        return total;
    }
}