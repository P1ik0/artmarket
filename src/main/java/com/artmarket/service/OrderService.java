package com.artmarket.service;

import com.artmarket.dto.request.OrderRequest;
import com.artmarket.dto.request.OrderStatusRequest;
import com.artmarket.dto.request.ResultFileRequest;
import com.artmarket.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {
    // Client
    OrderResponse createOrder(String clientEmail, OrderRequest request);
    List<OrderResponse> getClientOrders(String clientEmail);
    OrderResponse getOrderById(String email, Long orderId);
    OrderResponse cancelOrder(String clientEmail, Long orderId);

    // Client actions on active orders
    OrderResponse approveOrder(String clientEmail, Long orderId);
    OrderResponse requestRevision(String clientEmail, Long orderId);

    // Artist
    List<OrderResponse> getArtistOrders(String artistEmail);
    OrderResponse acceptOrder(String artistEmail, Long orderId);
    OrderResponse declineOrder(String artistEmail, Long orderId);
    OrderResponse changeStatus(String artistEmail, Long orderId, OrderStatusRequest request);
    OrderResponse uploadResult(String artistEmail, Long orderId, ResultFileRequest request);
}
