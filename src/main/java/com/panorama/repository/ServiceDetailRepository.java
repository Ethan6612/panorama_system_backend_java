package com.panorama.repository;

import com.panorama.entity.ServiceDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServiceDetailRepository extends JpaRepository<ServiceDetail, Integer> {
    Optional<ServiceDetail> findByName(String name);
}
