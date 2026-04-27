package com.panorama.repository;

import com.panorama.entity.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Integer> {
    List<UserFavorite> findByUserId(Integer userId);
    Optional<UserFavorite> findByUserIdAndLocationId(Integer userId, Integer locationId);
}
