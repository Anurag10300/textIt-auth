package com.text.auth.repository;

import com.text.auth.entity.UserInformation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthenticationRepository extends JpaRepository<UserInformation, Long> {

    public Optional<UserInformation> findByEmail(String email);
}
