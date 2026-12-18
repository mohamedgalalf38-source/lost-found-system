package com.lostfound.system.controller;

import com.lostfound.system.dto.ClaimRequest;
import com.lostfound.system.dto.ClaimResponse;
import com.lostfound.system.service.ClaimService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService service;

    @PostMapping("/items/{itemId}")
    public ClaimResponse create(
            @PathVariable Long itemId,
            @Valid @RequestBody ClaimRequest request,
            Authentication authentication) {
        return service.create(itemId, request, authentication.getName());
    }

    @GetMapping("/my-claims")
    public List<ClaimResponse> mine(Authentication authentication) {
        return service.mine(authentication.getName());
    }

    @GetMapping("/received")
    public List<ClaimResponse> received(Authentication authentication) {
        return service.received(authentication.getName());
    }

    @PutMapping("/{id}/approve")
    public ClaimResponse approve(@PathVariable Long id, Authentication authentication) {
        return service.approve(id, authentication.getName());
    }

    @PutMapping("/{id}/reject")
    public ClaimResponse reject(@PathVariable Long id, Authentication authentication) {
        return service.reject(id, authentication.getName());
    }
}
