package com.airuchat.controller;

import com.airuchat.model.Message;
import com.airuchat.model.User;
import com.airuchat.repository.MessageRepository;
import com.airuchat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
public class IndexController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;

    @GetMapping("/")
    public String home(Model model, Authentication auth) {
        if (auth == null || auth.getName() == null) {
            model.addAttribute("errorMessage", "Không tìm thấy thông tin người dùng!");
            return "login";
        }
        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username);
        if (currentUser == null) {
            model.addAttribute("errorMessage", "Không tìm thấy người dùng!");
            return "login";
        }
        model.addAttribute("currentUser", currentUser);
        return "home";
    }

    @GetMapping("/messages")
    public String messages(Model model, Authentication auth, @RequestParam(value = "recipient", required = false) String recipientUsername) {
        if (auth == null || auth.getName() == null) {
            model.addAttribute("errorMessage", "Không tìm thấy thông tin người dùng!");
            return "login";
        }

        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username);
        if (currentUser == null) {
            model.addAttribute("errorMessage", "Không tìm thấy người dùng!");
            return "login";
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("username", username);

        Set<User> conversationUsers = new HashSet<>();
        try {
            conversationUsers = messageRepository.findConversationUsers(currentUser);
            conversationUsers.removeIf(user -> user == null || user.getUsername() == null);
        } catch (Exception e) {
            System.err.println("Lỗi khi lấy danh sách hội thoại: " + e.getMessage());
        }
        model.addAttribute("conversations", conversationUsers);

        if (recipientUsername != null && !recipientUsername.isEmpty() && !recipientUsername.equals(username)) {
            User recipient = userRepository.findByUsername(recipientUsername);
            if (recipient != null) {
                List<Message> messages = Collections.emptyList();
                try {
                    messages = messageRepository.findBySenderAndRecipientOrRecipientAndSenderOrderByTimestampAsc(
                            currentUser, recipient);
                    messages.removeIf(msg -> msg == null || msg.getSender() == null || msg.getSender().getUsername() == null || msg.getContent() == null);
                    System.out.println("Messages for: " + username + " and " + recipientUsername + " : " + messages.size());
                    for (Message msg : messages) {
                        System.out.println("Sender: " + msg.getSender().getUsername() + ", Content: " + msg.getContent());
                    }
                } catch (Exception e) {
                    System.err.println("Lỗi khi lấy tin nhắn: " + e.getMessage());
                }
                model.addAttribute("messages", messages);
                model.addAttribute("recipient", recipientUsername);
                model.addAttribute("recipientUser", recipient);
            } else {
                model.addAttribute("messages", Collections.emptyList());
                model.addAttribute("recipient", "");
                model.addAttribute("recipientUser", null);
            }
        } else {
            model.addAttribute("messages", Collections.emptyList());
            model.addAttribute("recipient", "");
            model.addAttribute("recipientUser", null);
        }
        return "messages";
    }
}