package com.itechshop.user.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.itechshop.user.domain.exception.EmailAlreadyExistsException;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.itechshop.user.domain.exception.UsernameAlreadyExistsException;
import com.itechshop.user.domain.model.Email;
import com.itechshop.user.domain.model.Password;
import com.itechshop.user.domain.model.Role;
import com.itechshop.user.domain.model.User;
import com.itechshop.user.domain.model.UserId;
import com.itechshop.user.domain.model.Username;
import com.itechshop.user.domain.port.PasswordHasher;
import com.itechshop.user.domain.port.UserRepository;

@ExtendWith (MockitoExtension.class)
public class RegisterUserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordHasher passwordHasher;

    RegisterUserService service; 


    @BeforeEach
    void setUp() {
        service = new RegisterUserService(userRepository, passwordHasher);
    }


    @Test 
    void shouldSaveUserWhenValid() {
        //Given
        RegisterUserCommand userCommand = new RegisterUserCommand("TestUser123", "test@example.com", "My.Secret!Password#123");
        Password hashedPassword = Password.fromHash("hashed");
        when(passwordHasher.hash(userCommand.plainPassword())).thenReturn(hashedPassword);

        //When
        UserId returnedId = service.register(userCommand);

        //Then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        
        assertEquals(new Username("TestUser123"), savedUser.getUsername());
        assertEquals(new Email("test@example.com"), savedUser.getEmail());
        assertEquals(hashedPassword, savedUser.getPassword());
        assertEquals(Role.CUSTOMER, savedUser.getRole());
        assertEquals(returnedId, savedUser.getUserId());
    }

    @Test
    void shouldRejectUsernameThatAlreadyExists() {
        //Given
        RegisterUserCommand userCommand = new RegisterUserCommand("TestUser123", "test@example.com", "My.Secret!Password#123");
        when(userRepository.existsByUsername(new Username("TestUser123"))).thenReturn(true);

        //Then
        assertThrows(UsernameAlreadyExistsException.class, ()  -> service.register(userCommand));
        verifyNoInteractions(passwordHasher);
        verify(userRepository, never()).save(any());

    }

    @Test
    void shouldRejectEmailThatAlreadyExists() {
        //Given
        RegisterUserCommand userCommand = new RegisterUserCommand("TestUser123", "test@example.com", "My.Secret!Password#123");
        when(userRepository.existsByEmail(new Email("test@example.com"))).thenReturn(true);

        //Then
        assertThrows(EmailAlreadyExistsException.class, ()  -> service.register(userCommand));
        verifyNoInteractions(passwordHasher);
        verify(userRepository, never()).save(any());
    }


    @Test 
    void shouldRejectWeakPassword() {
        //Given
        RegisterUserCommand userCommand = new RegisterUserCommand("TestUser123", "test@example.com", "weak");

        //Then
        assertThrows(IllegalArgumentException.class, () -> service.register(userCommand));
        verifyNoInteractions(passwordHasher, userRepository);
        verify(userRepository, never()).save(any());
    }


}
