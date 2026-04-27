package com.panorama.repository;

import com.panorama.entity.GovernmentUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GovernmentUserRepository extends JpaRepository<GovernmentUser, Integer> {
    Optional<GovernmentUser> findByUsername(String username);
    Optional<GovernmentUser> findByEmail(String email);
}
