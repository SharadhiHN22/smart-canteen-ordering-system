package com.canteen.service;

import com.canteen.dto.MenuItemDto;
import com.canteen.entity.MenuItem;
import com.canteen.exception.ResourceNotFoundException;
import com.canteen.repository.MenuItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuItemServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private MenuItemService menuItemService;

    private MenuItem item1;
    private MenuItem item2;

    @BeforeEach
    void setUp() {
        item1 = new MenuItem("Veg Burger", "Crispy patty burger", new BigDecimal("70.00"), true);
        item1.setId(1L);

        item2 = new MenuItem("Cold Coffee", "Chilled espresso", new BigDecimal("40.00"), false);
        item2.setId(2L);
    }

    @Test
    @DisplayName("Should retrieve only available menu items for students")
    void testGetOnlyAvailableMenuItems() {
        when(menuItemRepository.findByAvailableTrue()).thenReturn(List.of(item1));

        List<MenuItemDto> result = menuItemService.getAllMenuItems(true);

        assertEquals(1, result.size());
        assertEquals("Veg Burger", result.get(0).getName());
        verify(menuItemRepository, times(1)).findByAvailableTrue();
    }

    @Test
    @DisplayName("Should retrieve all menu items for admin including unavailable")
    void testGetAllMenuItemsForAdmin() {
        when(menuItemRepository.findAll()).thenReturn(List.of(item1, item2));

        List<MenuItemDto> result = menuItemService.getAllMenuItems(false);

        assertEquals(2, result.size());
        verify(menuItemRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should create a new menu item")
    void testCreateMenuItem() {
        MenuItemDto dto = new MenuItemDto(null, "Veg Roll", "Spicy roll", new BigDecimal("60.00"), true, null, null);

        MenuItem saved = new MenuItem("Veg Roll", "Spicy roll", new BigDecimal("60.00"), true);
        saved.setId(3L);

        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(saved);

        MenuItemDto created = menuItemService.createMenuItem(dto);

        assertNotNull(created);
        assertEquals(3L, created.getId());
        assertEquals("Veg Roll", created.getName());
        verify(menuItemRepository, times(1)).save(any(MenuItem.class));
    }

    @Test
    @DisplayName("Should toggle item availability")
    void testToggleAvailability() {
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(item1));
        when(menuItemRepository.save(item1)).thenReturn(item1);

        MenuItemDto updated = menuItemService.toggleAvailability(1L, false);

        assertFalse(updated.getAvailable());
        verify(menuItemRepository, times(1)).save(item1);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for non-existing menu item")
    void testGetMenuItemNotFound() {
        when(menuItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> menuItemService.getMenuItemById(99L));
    }
}
