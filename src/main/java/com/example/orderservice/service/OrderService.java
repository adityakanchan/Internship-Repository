package com.example.orderservice.service;

import com.example.orderservice.dto.OrderDTO;
import com.example.orderservice.dto.OrderItemDTO;
import com.example.orderservice.dto.OrderStatusHistoryDTO;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderItem;
import com.example.orderservice.model.OrderStatusHistory;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.repository.OrderStatusHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderStatusHistoryRepository statusHistoryRepository;

    //@Transactional
    public OrderDTO createOrder(String userId, List<OrderItemDTO> orderItems) {
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        // Add order items
        if (orderItems != null) {
            List<OrderItem> items = orderItems.stream()
                .map(itemDTO -> {
                    OrderItem item = new OrderItem();
                    item.setOrder(order);
                    item.setItemName(itemDTO.getItemName());
                    item.setQuantity(itemDTO.getQuantity());
                    return item;
                })
                .collect(Collectors.toList());
            order.setOrderItems(items);
        }
        
        Order savedOrder = orderRepository.save(order);
        
        // Create initial status history
        OrderStatusHistory statusHistory = new OrderStatusHistory();
        statusHistory.setOrder(savedOrder);
        statusHistory.setStatus("CREATED");
        statusHistory.setTimestamp(LocalDateTime.now());
        statusHistory.setComment("Order created");
        statusHistoryRepository.save(statusHistory);
        
        return convertToDTO(savedOrder);
    }

    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return convertToDTO(order);
    }

    public List<OrderDTO> getOrdersByUser(String userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long id, String newStatus, String comment) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());
        Order savedOrder = orderRepository.save(order);
        
        // Create status history entry
        OrderStatusHistory statusHistory = new OrderStatusHistory();
        statusHistory.setOrder(savedOrder);
        statusHistory.setStatus(newStatus);
        statusHistory.setTimestamp(LocalDateTime.now());
        statusHistory.setComment(comment);
        statusHistoryRepository.save(statusHistory);
        
        return convertToDTO(savedOrder);
    }

    public List<OrderStatusHistoryDTO> getOrderStatusHistory(Long orderId) {
        return statusHistoryRepository.findByOrderIdOrderByTimestampDesc(orderId).stream()
                .map(this::convertToStatusHistoryDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO cancelOrder(Long id) {
        return updateOrderStatus(id, "CANCELLED", "Order cancelled by user");
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        
        List<OrderStatusHistoryDTO> history = order.getStatusHistory().stream()
                .map(this::convertToStatusHistoryDTO)
                .collect(Collectors.toList());
        dto.setStatusHistory(history);
        
        List<OrderItemDTO> items = order.getOrderItems().stream()
                .map(this::convertToOrderItemDTO)
                .collect(Collectors.toList());
        dto.setOrderItems(items);
        
        return dto;
    }

    private OrderItemDTO convertToOrderItemDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        dto.setItemName(item.getItemName());
        dto.setQuantity(item.getQuantity());
        return dto;
    }

    private OrderStatusHistoryDTO convertToStatusHistoryDTO(OrderStatusHistory history) {
        OrderStatusHistoryDTO dto = new OrderStatusHistoryDTO();
        dto.setId(history.getId());
        dto.setStatus(history.getStatus());
        dto.setTimestamp(history.getTimestamp());
        dto.setComment(history.getComment());
        return dto;
    }
} 