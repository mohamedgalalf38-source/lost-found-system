package com.lostfound.system.dto;

import com.lostfound.system.enums.ItemStatus;
import com.lostfound.system.enums.ItemType;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ItemResponse(
        Long id,
        String title,
        String description,
        String category,
        String location,
        String imageUrl,
        LocalDate eventDate,
        ItemType type,
        ItemStatus status,
        String ownerName,
        LocalDateTime createdAt) {}
