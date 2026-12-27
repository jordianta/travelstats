package com.trebol.travelstats.services;

import com.trebol.travelstats.domainobjects.User;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@Component
public class CurrentUserProvider {

    private final UserService userService;

    public User getCurrentUser() {
        final var authentication = SecurityContextHolder.getContext().getAuthentication();
        return userService.findByUserName(authentication.getName());
    }
}
