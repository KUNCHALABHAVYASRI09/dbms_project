package com.configui.backend.repository;

import com.configui.backend.entity.SettingValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettingValueRepository extends JpaRepository<SettingValue, Long> {
    @Query("SELECT sv FROM SettingValue sv " +
           "JOIN FETCH sv.profile p " +
           "JOIN FETCH p.environment " +
           "JOIN FETCH sv.settingDefinition sd " +
           "JOIN FETCH sd.application " +
           "JOIN FETCH sd.category " +
           "JOIN FETCH sv.updatedBy " +
           "ORDER BY sv.valueId")
    List<SettingValue> findAllWithDetails();
}
