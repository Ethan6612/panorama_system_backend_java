package com.panorama.repository;

import com.panorama.entity.Panorama;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PanoramaRepository extends JpaRepository<Panorama, Integer> {
    Page<Panorama> findByStatus(Panorama.Status status, Pageable pageable);
    
    @Query("SELECT p FROM Panorama p WHERE p.status = :status AND (p.description LIKE %:keyword%)")
    Page<Panorama> searchByKeyword(String status, String keyword, Pageable pageable);
    
    List<Panorama> findByStatusOrderByCreatedAtDesc(Panorama.Status status);
}
