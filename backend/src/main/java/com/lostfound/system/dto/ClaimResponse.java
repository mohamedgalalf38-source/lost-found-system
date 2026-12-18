package com.lostfound.system.dto;

import com.lostfound.system.enums.ClaimStatus;
import java.time.LocalDateTime;

public record ClaimResponse(
        Long id,
        String message,
        ClaimStatus status,
        Long itemId,
        String itemTitle,
        String claimantName,
        LocalDateTime createdAt) {}
