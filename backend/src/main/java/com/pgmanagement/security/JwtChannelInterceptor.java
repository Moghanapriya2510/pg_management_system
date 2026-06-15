package com.pgmanagement.security;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * Authenticates the STOMP CONNECT frame using the same JWT as the REST API.
 * On success the authenticated user becomes the session Principal, which is
 * what {@code convertAndSendToUser(email, ...)} routes against.
 */
@Component
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new MessagingException("Missing or malformed Authorization header on CONNECT");
            }
            String jwt = authHeader.substring(7);
            String email = jwtUtil.extractUsername(jwt);
            if (email == null) {
                throw new MessagingException("Invalid token");
            }
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);
            if (!Boolean.TRUE.equals(jwtUtil.validateToken(jwt, userDetails))) {
                throw new MessagingException("Invalid or expired token");
            }
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            accessor.setUser(auth); // auth.getName() == email → user-destination routing works
        }
        return message;
    }
}
