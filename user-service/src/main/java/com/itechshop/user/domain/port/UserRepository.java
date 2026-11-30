package com.itechshop.user.domain.port;

import com.itechshop.user.domain.model.User;
import com.itechshop.user.domain.model.Username;
import com.itechshop.user.domain.model.Email;

public interface UserRepository {
    boolean existsByUsername(Username username);
    boolean existsByEmail(Email email);
    void save(User user);
}
