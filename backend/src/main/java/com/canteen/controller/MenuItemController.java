package com.canteen.controller;

import com.canteen.dto.ApiResponse;
import com.canteen.dto.MenuItemDto;
import com.canteen.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MenuItemDto>>> getAllMenuItems(
            @RequestParam(name = "all", defaultValue = "false") boolean all) {
        List<MenuItemDto> items = menuItemService.getAllMenuItems(!all);
        return ResponseEntity.ok(ApiResponse.ok("Menu items retrieved", items));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MenuItemDto>> getMenuItemById(@PathVariable Long id) {
        MenuItemDto item = menuItemService.getMenuItemById(id);
        return ResponseEntity.ok(ApiResponse.ok("Menu item retrieved", item));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemDto>> createMenuItem(@Valid @RequestBody MenuItemDto dto) {
        MenuItemDto created = menuItemService.createMenuItem(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Menu item created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemDto>> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItemDto dto) {
        MenuItemDto updated = menuItemService.updateMenuItem(id, dto);
        return ResponseEntity.ok(ApiResponse.ok("Menu item updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteMenuItem(@PathVariable Long id) {
        menuItemService.deleteMenuItem(id);
        return ResponseEntity.ok(ApiResponse.ok("Menu item deleted successfully"));
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemDto>> toggleAvailability(
            @PathVariable Long id,
            @RequestParam(name = "available") boolean available) {
        MenuItemDto updated = menuItemService.toggleAvailability(id, available);
        return ResponseEntity.ok(ApiResponse.ok("Item availability updated", updated));
    }
}
