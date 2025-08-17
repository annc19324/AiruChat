package com.airuchat.controller;

import com.airuchat.model.Message;
import com.airuchat.model.User;
import com.airuchat.repository.MessageRepository;
import com.airuchat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @MessageMapping("/sendMessage")
    public void sendPrivateMessage(@Payload ChatMessage chatMessage, Principal principal) {
        if (principal == null || principal.getName() == null) {
            System.err.println("Error: No authenticated user");
            return;
        }
        if (!principal.getName().equals(chatMessage.getSender())) {
            System.err.println("Error: Sender mismatch. Expected=" + principal.getName() + ", Got=" + chatMessage.getSender());
            return;
        }

        System.out.println("Received message: Sender=" + chatMessage.getSender() +
                ", Recipient=" + chatMessage.getRecipient() + ", Content=" + chatMessage.getContent());

        User sender = userRepository.findByUsername(chatMessage.getSender());
        User recipient = userRepository.findByUsername(chatMessage.getRecipient());

        if (sender == null || recipient == null) {
            System.err.println("Error: Sender or recipient not found. Sender=" +
                    (sender != null ? sender.getUsername() : "null") + ", Recipient=" +
                    (recipient != null ? recipient.getUsername() : "null"));
            return;
        }

        if (sender.getUsername().equals(recipient.getUsername())) {
            System.err.println("Error: Cannot send message to self.");
            return;
        }

        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            Message message = new Message();
            message.setSender(sender);
            message.setRecipient(recipient);
            message.setContent(chatMessage.getContent());
            message.setTimestamp(timestamp);
            Message savedMessage = messageRepository.save(message);

            if (savedMessage.getId() == null) {
                System.err.println("Error: Failed to save message: " + chatMessage.getContent());
                return;
            }
            System.out.println("Saved message: ID=" + savedMessage.getId() + ", Sender=" + sender.getUsername() +
                    ", Recipient=" + recipient.getUsername() + ", Content=" + savedMessage.getContent());

            chatMessage.setTimestamp(timestamp);
            chatMessage.setSenderAvatar(sender.getAvatar() != null ? sender.getAvatar() : "/images/default-avatar.png");

            messagingTemplate.convertAndSendToUser(
                    recipient.getUsername(),
                    "/queue/messages",
                    chatMessage
            );
            System.out.println("Sent message to recipient: " + recipient.getUsername());

            messagingTemplate.convertAndSendToUser(
                    sender.getUsername(),
                    "/queue/messages",
                    chatMessage
            );
            System.out.println("Sent message to sender: " + sender.getUsername());
        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
        }
    }
}