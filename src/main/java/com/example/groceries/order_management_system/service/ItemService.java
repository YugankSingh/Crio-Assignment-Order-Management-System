package com.example.groceries.order_management_system.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.groceries.order_management_system.dto.request.ItemRequest;
import com.example.groceries.order_management_system.dto.response.ItemResponse;
import com.example.groceries.order_management_system.exception.ResourceNotFoundException;
import com.example.groceries.order_management_system.model.Item;
import com.example.groceries.order_management_system.repository.ItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itemRepository;

    public List<ItemResponse> findAll() {
        return itemRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ItemResponse findById(Long id) {
        return toResponse(getItem(id));
    }

    public List<ItemResponse> findByCategory(String category) {
        return itemRepository.findByCategory(category).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ItemResponse> search(String name) {
        return itemRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ItemResponse create(ItemRequest request) {
        Item item = Item.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stockQuantity(request.stockQuantity())
                .category(request.category())
                .build();
        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse update(Long id, ItemRequest request) {
        Item item = getItem(id);
        item.setName(request.name());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setStockQuantity(request.stockQuantity());
        item.setCategory(request.category());
        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        Item item = getItem(id);
        item.setDeletedAt(LocalDateTime.now());
        itemRepository.save(item);
    }

    Item getItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item", id));
    }

    private ItemResponse toResponse(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getStockQuantity(),
                item.getCategory(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
