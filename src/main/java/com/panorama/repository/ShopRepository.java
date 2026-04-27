package com.panorama.repository;

import com.panorama.entity.Shop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ShopRepository extends JpaRepository<Shop, Integer> {
    boolean existsByUsername(String username);
    
    @Query("SELECT s FROM Shop s WHERE s.auditStatus = 'approved' AND s.status = true")
    Page<Shop> findApprovedShops(Pageable pageable);
    
    Page<Shop> findByAuditStatus(String auditStatus, Pageable pageable);
    
    long countByAuditStatus(String auditStatus);
    
    @Query("SELECT s FROM Shop s WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.province) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.city) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.district) LIKE LOWER(CONCAT('%', :keyword, '%')))" )
    Page<Shop> findAllWithKeyword(String keyword, Pageable pageable);
    
    @Query("SELECT s FROM Shop s WHERE (s.auditStatus IS NULL OR s.auditStatus = '' OR s.auditStatus = 'pending') " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Shop> findPendingShops(String keyword, Pageable pageable);
    
    @Query("SELECT s FROM Shop s WHERE s.auditStatus = :status " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Shop> findByAuditStatus(String keyword, String status, Pageable pageable);
}
