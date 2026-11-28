package com.restaurant.server.menu;

import com.restaurant.shared.dto.CategoryDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MenuService {

    private final MenuItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final ApplicationEventPublisher events;

    public MenuService(MenuItemRepository itemRepository,
                       CategoryRepository categoryRepository,
                       ApplicationEventPublisher events) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.events = events;
    }

    // ---------- reading ----------

    @Transactional(readOnly = true)
    public List<MenuItemDTO> getMenu(Long categoryId) {
        List<MenuItem> items = categoryId == null
                ? itemRepository.findAllOrdered()
                : itemRepository.findByCategory(categoryId);
        return items.stream().map(MenuMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public MenuItemDTO getItem(Long id) {
        return MenuMapper.toDto(find(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryDTO> getCategories() {
        return categoryRepository.findAllOrdered().stream().map(MenuMapper::toDto).toList();
    }

    // ---------- availability (sold-out control) ----------

    @Transactional
    public MenuItemDTO setAvailability(Long id, boolean available) {
        MenuItem item = find(id);
        item.setAvailable(available);
        MenuItemDTO dto = MenuMapper.toDto(itemRepository.save(item));
        events.publishEvent(new MenuItemChangedEvent(dto));
        return dto;
    }

    // ---------- item management ----------

    @Transactional
    public MenuItemDTO createItem(MenuItemDTO dto) {
        MenuItem item = new MenuItem();
        apply(item, dto);
        MenuItemDTO saved = MenuMapper.toDto(itemRepository.save(item));
        events.publishEvent(new MenuItemChangedEvent(saved));
        return saved;
    }

    @Transactional
    public MenuItemDTO updateItem(Long id, MenuItemDTO dto) {
        MenuItem item = find(id);
        apply(item, dto);
        MenuItemDTO saved = MenuMapper.toDto(itemRepository.save(item));
        events.publishEvent(new MenuItemChangedEvent(saved));
        return saved;
    }

    @Transactional
    public void deleteItem(Long id) {
        itemRepository.delete(find(id));
    }

    // ---------- category management ----------

    @Transactional
    public CategoryDTO createCategory(CategoryDTO dto) {
        if (dto.name() == null || dto.name().isBlank()) {
            throw badRequest("Category name is required");
        }
        Category saved = categoryRepository.save(new Category(dto.name().trim(), dto.displayOrder()));
        return MenuMapper.toDto(saved);
    }

    // ---------- helpers ----------

    private MenuItem find(Long id) {
        return itemRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item " + id + " not found"));
    }

    private void apply(MenuItem item, MenuItemDTO dto) {
        if (dto.name() == null || dto.name().isBlank()) {
            throw badRequest("Name is required");
        }
        if (dto.price() == null || dto.price().signum() <= 0) {
            throw badRequest("Price must be greater than zero");
        }
        if (dto.categoryId() == null) {
            throw badRequest("categoryId is required");
        }
        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> badRequest("Unknown categoryId " + dto.categoryId()));

        item.setName(dto.name().trim());
        item.setDescription(dto.description());
        item.setPrice(dto.price());
        item.setCategory(category);
        item.setImageUrl(dto.imageUrl());
        item.setAvailable(dto.available());
        item.setRequiresDoneness(dto.requiresDoneness());
        item.getExtras().clear();
        dto.extras().forEach(e -> item.getExtras().add(new MenuExtra(e.name(), e.price())));
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
