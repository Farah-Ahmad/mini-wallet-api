package com.farah.mini_wallet_api.repository;

import com.farah.mini_wallet_api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);
}