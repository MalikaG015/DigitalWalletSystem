package com.digitalwallet.repository;

import com.digitalwallet.domain.entity.User;
import com.digitalwallet.domain.valueobject.Email;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(Email email);

    Optional<User> findByEmail_Value(String email);

    boolean existsByEmail(Email email);

    boolean existsByEmail_Value(String email);
}
