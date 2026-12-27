package com.trebol.travelstats.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class DBUserDetailsServiceTest {

    @Mock
    private UserService userService;

    @Test
    void loadUserByUsername_UnknownUser() {
        final var userDetailsService = new DBUserDetailsService(userService);

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername("unknown"));
    }
}
