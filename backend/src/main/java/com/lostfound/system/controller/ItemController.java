package com.lostfound.system.controller;

import com.lostfound.system.dto.ItemRequest;
import com.lostfound.system.dto.ItemResponse;
import com.lostfound.system.service.ItemService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService service;

    @GetMapping
    public List<ItemResponse> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public ItemResponse one(@PathVariable Long id) {
        return service.one(id);
    }

    @GetMapping("/search")
    public List<ItemResponse> search(@RequestParam String keyword) {
        return service.search(keyword);
    }

    @GetMapping("/my-items")
    public List<ItemResponse> mine(Authentication authentication) {
        return service.mine(authentication.getName());
    }

    @PostMapping
    public ItemResponse create(
            @Valid @RequestBody ItemRequest request,
            Authentication authentication) {
        return service.create(request, authentication.getName());
    }

    @PutMapping("/{id}")
    public ItemResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request,
            Authentication authentication) {
        return service.update(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, Authentication authentication) {
        service.delete(id, authentication.getName());
    }
}
