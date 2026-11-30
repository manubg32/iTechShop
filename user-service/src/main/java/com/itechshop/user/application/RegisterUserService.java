package com.itechshop.user.application;

import java.util.UUID;

import com.itechshop.user.domain.exception.EmailAlreadyExistsException;
import com.itechshop.user.domain.exception.UsernameAlreadyExistsException;
import com.itechshop.user.domain.model.Email;
import com.itechshop.user.domain.model.Password;
import com.itechshop.user.domain.model.PasswordPolicy;
import com.itechshop.user.domain.model.Role;
import com.itechshop.user.domain.model.User;
import com.itechshop.user.domain.model.UserId;
import com.itechshop.user.domain.model.Username;
import com.itechshop.user.domain.port.PasswordHasher;
import com.itechshop.user.domain.port.UserRepository;

public class RegisterUserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public RegisterUserService(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public UserId register(RegisterUserCommand command) {

        PasswordPolicy.validate(command.plainPassword());

        Email email = new Email(command.email());
        Username username = new Username(command.username());

        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username.toString());
        }

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email.toString());
        }


        Password password = passwordHasher.hash(command.plainPassword());


        User user = new User(
            new UserId(UUID.randomUUID()),
            username,
            email,
            password,
            Role.CUSTOMER
        );

        userRepository.save(user);
        return user.getUserId();
    }
}
