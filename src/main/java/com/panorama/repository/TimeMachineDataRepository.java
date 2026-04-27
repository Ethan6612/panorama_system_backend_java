package com.panorama.repository;

import com.panorama.entity.TimeMachineData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimeMachineDataRepository extends JpaRepository<TimeMachineData, String> {
    List<TimeMachineData> findByLocationId(Integer locationId);
    List<TimeMachineData> findByPanoramaId(Integer panoramaId);
}
