package com.voicerecognition.repository;

import com.voicerecognition.entity.DailyUsage;
import com.voicerecognition.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DailyUsageRepository extends JpaRepository<DailyUsage, Long> {
    
    Optional<DailyUsage> findByUserAndUsageDate(User user, LocalDate usageDate);
    
    Optional<DailyUsage> findByUserIdAndUsageDate(Long userId, LocalDate usageDate);
}