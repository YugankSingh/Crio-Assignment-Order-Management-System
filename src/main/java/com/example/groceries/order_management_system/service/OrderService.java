package com.example.groceries.order_management_system.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.groceries.order_management_system.dto.request.OrderRequest;
import com.example.groceries.order_management_system.dto.response.ItemResponse;
import com.example.groceries.order_management_system.dto.response.OrderResponse;
import com.example.groceries.order_management_system.exception.ResourceNotFoundException;
import com.example.groceries.order_management_system.model.Item;
import com.example.groceries.order_management_system.model.Order;
import com.example.groceries.order_management_system.model.User;
import com.example.groceries.order_management_system.model.enums.OrderStatus;
import com.example.groceries.order_management_system.repository.ItemRepository;
import com.example.groceries.order_management_system.repository.OrderRepository;
import com.example.groceries.order_management_system.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse findById(Long id) {
        return toResponse(getOrder(id));
    }

    public List<OrderResponse> findByUser(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse create(OrderRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.userId()));

        List<Item> items = resolveItems(request.itemIds());
        BigDecimal totalAmount = computeTotal(items);

        Order order = Order.builder()
                .user(user)
                .items(items)
                .status(request.status())
                .totalAmount(totalAmount)
                .notes(request.notes())
                .build();
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse update(Long id, OrderRequest request) {
        Order order = getOrder(id);

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.userId()));

        List<Item> items = resolveItems(request.itemIds());
        BigDecimal totalAmount = computeTotal(items);

        order.setUser(user);
        order.setItems(items);
        order.setStatus(request.status());
        order.setTotalAmount(totalAmount);
        order.setNotes(request.notes());
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus status) {
        Order order = getOrder(id);
        order.setStatus(status);
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public void delete(Long id) {
        Order order = getOrder(id);
        order.setDeletedAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    private List<Item> resolveItems(List<Long> itemIds) {
        return itemIds.stream()
                .map(itemId -> itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item", itemId)))
                .collect(Collectors.toList());
    }

    private BigDecimal computeTotal(List<Item> items) {
        return items.stream()
                .map(Item::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    private OrderResponse toResponse(Order order) {
        List<ItemResponse> itemResponses = order.getItems().stream()
                .map(item -> new ItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getStockQuantity(),
                item.getCategory(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        ))
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getUser().getName(),
                itemResponses,
                order.getStatus(),
                order.getTotalAmount(),
                order.getNotes(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
