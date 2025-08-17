package com.product.dttProcuct.dto;

import com.product.dttProcuct.enums.CommandStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class CommandDto {
    private Long id;
    @NotNull
    private CommandStatus status;
    private LocalDateTime createdAt;
    @NotNull
    private Long personId;
    @NotNull
    private List<Long> productIds;
}