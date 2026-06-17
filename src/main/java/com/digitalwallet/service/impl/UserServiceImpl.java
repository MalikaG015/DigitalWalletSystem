package com.digitalwallet.service.impl;

import com.digitalwallet.domain.entity.User;
import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.domain.enums.WalletStatus;
import com.digitalwallet.domain.valueobject.Email;
import com.digitalwallet.domain.valueobject.Money;
import com.digitalwallet.exception.DuplicateUserException;
import com.digitalwallet.exception.UserNotFoundException;
import com.digitalwallet.repository.UserRepository;
import com.digitalwallet.repository.WalletRepository;
import com.digitalwallet.service.UserService;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User createUser(String email, String firstName, String lastName, String currency, String password) {
        Email userEmail = Email.of(email);
        if (userRepository.existsByEmail(userEmail)) {
            throw new DuplicateUserException(email);
        }

        User user = User.builder()
                .email(userEmail)
                .firstName(firstName)
                .lastName(lastName)
                .active(true)
                .passwordHash(passwordEncoder.encode(password))
                .build();

        User savedUser = userRepository.save(user);

        Wallet wallet = Wallet.builder()
                .user(savedUser)
                .balance(Money.zero(currency))
                .status(WalletStatus.ACTIVE)
                .build();

        walletRepository.save(wallet);
        savedUser.setWallet(wallet);
        return savedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(UUID userId) {
        return userRepository.findById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(Email email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(Email email) {
        return userRepository.existsByEmail(email);
    }

    public User getUserOrThrow(UUID userId) {
        return findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }
}
