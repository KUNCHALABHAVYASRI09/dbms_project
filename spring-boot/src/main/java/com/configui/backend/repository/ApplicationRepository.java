package com.configui.backend.repository;

import com.configui.backend.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    @Query("SELECT a FROM Application a JOIN FETCH a.owner ORDER BY a.appCode")
    List<Application> findAllByOrderByAppCodeAsc();
}
