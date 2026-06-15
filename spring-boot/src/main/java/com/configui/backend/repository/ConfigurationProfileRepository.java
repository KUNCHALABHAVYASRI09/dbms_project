package com.configui.backend.repository;

import com.configui.backend.entity.ConfigurationProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConfigurationProfileRepository extends JpaRepository<ConfigurationProfile, Long> {
    @Query("SELECT cp FROM ConfigurationProfile cp JOIN FETCH cp.application JOIN FETCH cp.environment JOIN FETCH cp.createdBy ORDER BY cp.profileId")
    List<ConfigurationProfile> findAllWithDetails();
}
