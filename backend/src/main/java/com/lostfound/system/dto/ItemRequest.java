package com.lostfound.system.dto;

import com.lostfound.system.enums.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ItemRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotBlank String category,
        @NotBlank String location,
        String imageUrl,
        LocalDate eventDate,
        @NotNull ItemType type) {}
