package com.product.dttProcuct.controller;

import com.product.dttProcuct.dto.CommandDto;
import com.product.dttProcuct.enums.CommandStatus;
import com.product.dttProcuct.exception.CommandNotFoundException;
import com.product.dttProcuct.service.CommandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/commands")
@RequiredArgsConstructor
public class CommandController {

    private final CommandService commandService;

    @PostMapping
    public ResponseEntity<CommandDto> createCommand(@RequestBody @Valid CommandDto dto, Authentication authentication) {
        if (dto == null) {
            return ResponseEntity.badRequest().build();
        }

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof OAuth2User)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        OAuth2User oauth2User = (OAuth2User) principal;
        String email = oauth2User.getAttribute("email");

        if (email == null || email.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return commandService.createCommand(dto, email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.badRequest().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommandDto> getCommandById(@PathVariable Long id) throws CommandNotFoundException {
        return commandService.getCommandById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<CommandDto> getAllCommands(@RequestParam int page, @RequestParam int size) {
        return commandService.getAllCommands(page, size);
    }

    @GetMapping("/user")
    public List<CommandDto> getCommandsByUserEmail(@RequestParam String userEmail, @RequestParam int page, @RequestParam int size) {
        return commandService.getCommandsByUserEmail(userEmail, page, size);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<CommandDto> updateCommandStatus(@PathVariable Long id, @RequestParam CommandStatus status) throws CommandNotFoundException {
        return commandService.updateCommandStatus(id, status)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCommand(@PathVariable Long id) throws CommandNotFoundException {
        commandService.deleteCommand(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status")
    public List<CommandDto> getCommandsByStatus(@RequestParam CommandStatus status, @RequestParam int page, @RequestParam int size) {
        return commandService.getCommandsByStatus(status, page, size);
    }

    @PutMapping("/{id}/products")
    public ResponseEntity<List<CommandDto>> updateCommandProducts(@PathVariable Long id, @RequestBody List<Long> productIds) throws CommandNotFoundException {
        return ResponseEntity.ok(commandService.updateCommandProducts(id, productIds));
    }

    @GetMapping("/{id}/total")
    public ResponseEntity<Double> calculateTotalPrice(@PathVariable Long id) throws CommandNotFoundException {
        return ResponseEntity.ok(commandService.calculateTotalPrice(id));
    }
}
