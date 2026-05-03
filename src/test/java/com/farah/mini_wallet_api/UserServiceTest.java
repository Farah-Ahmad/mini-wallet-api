package com.farah.mini_wallet_api;

import com.farah.mini_wallet_api.model.User;
import com.farah.mini_wallet_api.repository.UserRepository;
import com.farah.mini_wallet_api.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_shouldSaveAndReturnUser() {
        User inputUser = new User(null, "Farah", "farah@example.com");
        User savedUser = new User(1L, "Farah", "farah@example.com");

        when(userRepository.save(inputUser)).thenReturn(savedUser);

        User result = userService.createUser(inputUser);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Farah", result.getName());
        assertEquals("farah@example.com", result.getEmail());

        verify(userRepository).save(inputUser);
    }

    @Test
    void getAllUsers_shouldReturnUsersList() {
        List<User> users = List.of(
                new User(1L, "Farah", "farah@example.com"),
                new User(2L, "Ahmad", "ahmad@example.com")
        );

        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("Farah", result.get(0).getName());
        assertEquals("Ahmad", result.get(1).getName());

        verify(userRepository).findAll();
    }

    @Test
    void getUserById_whenUserExists_shouldReturnUser() {
        User user = new User(1L, "Farah", "farah@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Farah", result.getName());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_whenUserDoesNotExist_shouldReturnNull() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        User result = userService.getUserById(99L);

        assertNull(result);

        verify(userRepository).findById(99L);
    }

    @Test
    void emailExists_whenEmailExists_shouldReturnTrue() {
        when(userRepository.existsByEmail("farah@example.com")).thenReturn(true);

        boolean result = userService.emailExists("farah@example.com");

        assertTrue(result);

        verify(userRepository).existsByEmail("farah@example.com");
    }

    @Test
    void emailExists_whenEmailDoesNotExist_shouldReturnFalse() {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);

        boolean result = userService.emailExists("new@example.com");

        assertFalse(result);

        verify(userRepository).existsByEmail("new@example.com");
    }
}