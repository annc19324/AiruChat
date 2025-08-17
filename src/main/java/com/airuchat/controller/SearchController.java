        package com.airuchat.controller;

import com.airuchat.model.User;
import com.airuchat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class SearchController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/search")
    @ResponseBody
    public List<User> searchUsers(@RequestParam(value = "query", required = false) String query, Authentication authentication) {
        if (query == null || query.isEmpty()) {
            return List.of();
        }
        String currentUsername = authentication.getName();
        // Fix: Pass a single query parameter
        List<User> users = userRepository.findByUsernameContainingIgnoreCaseOrNameContainingIgnoreCase(query);
        users.sort((u1, u2) -> {
            if (u1.getUsername().equalsIgnoreCase(query)) return -1;
            if (u2.getUsername().equalsIgnoreCase(query)) return 1;
            return u1.getUsername().compareToIgnoreCase(u2.getUsername());
        });
        return users.stream()
                .filter(user -> !user.getUsername().equals(currentUsername))
                .collect(Collectors.toList());
    }
}