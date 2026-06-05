package com.artmarket.service.impl;

import com.artmarket.dto.request.ChatMessageRequest;
import com.artmarket.dto.response.ChatMessageResponse;
import com.artmarket.entity.ChatMessage;
import com.artmarket.entity.Order;
import com.artmarket.entity.User;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.mapper.ChatMessageMapper;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.ChatMessageRepository;
import com.artmarket.repository.OrderRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final ChatMessageMapper chatMessageMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(String email, Long orderId) {
        Order order = getOrderVerifyParticipant(email, orderId);
        return chatMessageMapper.toResponseList(
                chatMessageRepository.findByOrderIdOrderBySentAtAsc(order.getId()));
    }

    @Override
    @Transactional
    public ChatMessageResponse sendMessage(String email, Long orderId, ChatMessageRequest request) {
        User user = getUserByEmail(email);
        Order order = getOrderVerifyParticipant(email, orderId);

        ChatMessage message = ChatMessage.builder()
                .order(order)
                .sender(user)
                .content(request.getContent())
                .imageUrl(request.getImageUrl())
                .isRead(false)
                .build();

        chatMessageRepository.save(message);
        return chatMessageMapper.toResponse(message);
    }

    private Order getOrderVerifyParticipant(String email, Long orderId) {
        User user = getUserByEmail(email);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));

        boolean isClient = order.getClient().getId().equals(user.getId());
        boolean isArtist = artistProfileRepository.findByUserId(user.getId())
                .map(p -> p.getId().equals(order.getArtist().getId()))
                .orElse(false);

        if (!isClient && !isArtist) {
            throw new AccessDeniedException("You are not a participant of this order");
        }
        return order;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
