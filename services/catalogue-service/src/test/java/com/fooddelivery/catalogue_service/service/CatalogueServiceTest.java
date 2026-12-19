package com.fooddelivery.catalogue_service.service;

import com.fooddelivery.catalogue_service.model.MenuItem;
import com.fooddelivery.catalogue_service.model.Restaurant;
import com.fooddelivery.catalogue_service.repository.MenuItemRepository;
import com.fooddelivery.catalogue_service.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.UUID;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Repositories are mocked here (JPA interfaces, no real DB needed) --
// same idea as MatchingServiceTest's manual instantiation, just with
// Mockito standing in for the repository instead of a real ConcurrentHashMap.
class CatalogueServiceTest {

    private RestaurantRepository restaurantRepository;
    private MenuItemRepository menuItemRepository;
    private CatalogueService catalogueService;
    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @BeforeEach
    void setUp() {
        restaurantRepository = mock(RestaurantRepository.class);
        menuItemRepository = mock(MenuItemRepository.class);
        catalogueService = new CatalogueService(restaurantRepository, menuItemRepository);
    }

    @Test
    void getAllRestaurants_noFilter_returnsEverythingFromRepository() {
        when(restaurantRepository.findAll()).thenReturn(List.of(new Restaurant("Pizza Place", "Monastir")));

        List<Restaurant> result = catalogueService.getAllRestaurants(null, null);

        assertEquals(1, result.size());
        verify(restaurantRepository).findAll();
    }

    @Test
    void getAllRestaurants_withNameFilter_usesNameSearchInsteadOfFindAll() {
        when(restaurantRepository.findByNameContainingIgnoreCase("pizza"))
                .thenReturn(List.of(new Restaurant("Pizza Place", "Monastir")));

        List<Restaurant> result = catalogueService.getAllRestaurants("pizza", null);

        assertEquals(1, result.size());
        verify(restaurantRepository).findByNameContainingIgnoreCase("pizza");
        verify(restaurantRepository, never()).findAll();
    }

    @Test
    void getMenuForRestaurant_returnsItemsForThatRestaurant() {
        when(menuItemRepository.findByRestaurantId(ID))
                .thenReturn(List.of(new MenuItem("Margherita", 1200, ID)));

        List<MenuItem> result = catalogueService.getMenuForRestaurant(ID);

        assertEquals(1, result.size());
        assertEquals("Margherita", result.get(0).getName());
    }

    @Test
    void deleteRestaurant_returnsFalseForUnknownId() {
        when(restaurantRepository.existsById(ID)).thenReturn(false);

        boolean result = catalogueService.deleteRestaurant(ID);

        assertFalse(result);
        verify(restaurantRepository, never()).deleteById(any());
    }

    @Test
    void deleteRestaurant_deletesWhenIdExists() {
        when(restaurantRepository.existsById(ID)).thenReturn(true);

        boolean result = catalogueService.deleteRestaurant(ID);

        assertTrue(result);
        verify(restaurantRepository).deleteById(ID);
    }
}
