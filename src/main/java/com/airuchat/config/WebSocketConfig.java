package com.airuchat.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
// kích hoạt websocket và message broke stomp
@EnableWebSocketMessageBroker

// triển khai giao diện để tùy chỉnh cấu hình websocket
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    // Cấu hình message broker
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // kích hoạt broker đơn giản, gửi tin nhắn đến các đích topic (public) và queue (private)
        config.enableSimpleBroker("/topic", "/queue");
        // đặt tiền tố app cho các đích xử lý tin nhắn
        config.setApplicationDestinationPrefixes("/app");
    }

    // Đăng ký endpoint WebSocket
    //STOMP Simple Text Oriented Messaging Protocol
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/chat")
                .setAllowedOrigins("http://localhost:8080")
                // hỗ trợ SockJS cho trình duyệt không hỗ trợ websocket
                .withSockJS();
    }

    // Cấu hình kênh inbound nhận tin nhắn
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    System.out.println("WebSocket connection attempt");
                }
                return message;
            }
        });
    }
}