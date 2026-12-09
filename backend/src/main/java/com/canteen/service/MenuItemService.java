package com.canteen.service;

import com.canteen.dto.MenuItemDto;
import com.canteen.entity.MenuItem;
import com.canteen.exception.ResourceNotFoundException;
import com.canteen.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;

    public MenuItemService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    public List<MenuItemDto> getAllMenuItems(boolean onlyAvailable) {
        List<MenuItem> items = onlyAvailable
                ? menuItemRepository.findByAvailableTrue()
                : menuItemRepository.findAll();

        return items.stream()
                .map(MenuItemDto::fromEntity)
                .collect(Collectors.toList());
    }

    public MenuItemDto getMenuItemById(Long id) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        return MenuItemDto.fromEntity(item);
    }

    @Transactional
    public MenuItemDto createMenuItem(MenuItemDto dto) {
        MenuItem item = new MenuItem(
                dto.getName().trim(),
                dto.getDescription() != null ? dto.getDescription().trim() : null,
                dto.getPrice(),
                dto.getAvailable() != null ? dto.getAvailable() : true,
                dto.getCategory(),
                dto.getImageUrl()
        );
        MenuItem saved = menuItemRepository.save(item);
        return MenuItemDto.fromEntity(saved);
    }

    @Transactional
    public MenuItemDto updateMenuItem(Long id, MenuItemDto dto) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));

        item.setName(dto.getName().trim());
        item.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        item.setPrice(dto.getPrice());
        if (dto.getAvailable() != null) {
            item.setAvailable(dto.getAvailable());
        }
        if (dto.getCategory() != null && !dto.getCategory().isBlank()) {
            item.setCategory(dto.getCategory().trim());
        }
        item.setImageUrl((dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) ? dto.getImageUrl().trim() : null);

        MenuItem updated = menuItemRepository.save(item);
        return MenuItemDto.fromEntity(updated);
    }

    @Transactional
    public void deleteMenuItem(Long id) {
        if (!menuItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Menu item not found with id: " + id);
        }
        menuItemRepository.deleteById(id);
    }

    @Transactional
    public MenuItemDto toggleAvailability(Long id, boolean available) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        item.setAvailable(available);
        MenuItem updated = menuItemRepository.save(item);
        return MenuItemDto.fromEntity(updated);
    }
}
