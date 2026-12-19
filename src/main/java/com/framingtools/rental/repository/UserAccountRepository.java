package com.framingtools.rental.repository;

import com.framingtools.rental.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount,Long> {
 Optional<UserAccount> findByEmail(String email);
}
