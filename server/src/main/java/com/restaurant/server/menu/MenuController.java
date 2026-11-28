package com.restaurant.server.menu;

import com.restaurant.shared.api.ApiPaths;
import com.restaurant.shared.dto.AvailabilityUpdateDTO;
import com.restaurant.shared.dto.CategoryDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.MENU)
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    /** GET /api/menu            -> whole menu (including sold-out items, flagged available=false)
     *  GET /api/menu?categoryId=2 -> one category */
    @GetMapping
    public List<MenuItemDTO> getMenu(@RequestParam(required = false) Long categoryId) {
        return menuService.getMenu(categoryId);
    }

    @GetMapping("/{id}")
    public MenuItemDTO getItem(@PathVariable Long id) {
        return menuService.getItem(id);
    }

    @GetMapping("/categories")
    public List<CategoryDTO> getCategories() {
        return menuService.getCategories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDTO createCategory(@RequestBody CategoryDTO dto) {
        return menuService.createCategory(dto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemDTO createItem(@RequestBody MenuItemDTO dto) {
        return menuService.createItem(dto);
    }

    @PutMapping("/{id}")
    public MenuItemDTO updateItem(@PathVariable Long id, @RequestBody MenuItemDTO dto) {
        return menuService.updateItem(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long id) {
        menuService.deleteItem(id);
    }

    /** PATCH /api/menu/{id}/availability  body: {"available": false} */
    @PatchMapping("/{id}/availability")
    public MenuItemDTO setAvailability(@PathVariable Long id, @RequestBody AvailabilityUpdateDTO body) {
        return menuService.setAvailability(id, body.available());
    }
}
