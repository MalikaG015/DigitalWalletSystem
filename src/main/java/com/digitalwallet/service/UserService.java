package com.digitalwallet.service;

import com.digitalwallet.domain.entity.User;
import com.digitalwallet.domain.valueobject.Email;
import java.util.Optional;
import java.util.UUID;

public interface UserService {

    User createUser(String email, String firstName, String lastName, String currency, String password);

    Optional<User> findById(UUID userId);

    Optional<User> findByEmail(Email email);

    boolean existsByEmail(Email email);
}
