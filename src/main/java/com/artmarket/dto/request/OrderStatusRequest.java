package com.artmarket.dto.request;

import com.artmarket.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderStatusRequest {

    @NotNull
    private OrderStatus status;
}
