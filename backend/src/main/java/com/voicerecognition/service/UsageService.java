package com.voicerecognition.service;

import com.voicerecognition.entity.DailyUsage;
import com.voicerecognition.entity.User;
import com.voicerecognition.repository.DailyUsageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class UsageService {
    
    @Autowired
    private DailyUsageRepository dailyUsageRepository;
    
    @Value("${recognition.daily.limit:3}")
    private int dailyLimit;
    
    public DailyUsage getOrCreateDailyUsage(User user) {
        LocalDate today = LocalDate.now();
        return dailyUsageRepository.findByUserAndUsageDate(user, today)
                .orElseGet(() -> {
                    DailyUsage usage = new DailyUsage();
                    usage.setUser(user);
                    usage.setUsageDate(today);
                    usage.setFreeUsedCount(0);
                    usage.setAdUnlockedCount(0);
                    return dailyUsageRepository.save(usage);
                });
    }
    
    @Transactional
    public boolean canUseRecognition(User user) {
        DailyUsage usage = getOrCreateDailyUsage(user);
        int totalUsed = usage.getFreeUsedCount() + usage.getAdUnlockedCount();
        return totalUsed < dailyLimit;
    }
    
    @Transactional
    public void incrementFreeUsage(User user) {
        DailyUsage usage = getOrCreateDailyUsage(user);
        usage.setFreeUsedCount(usage.getFreeUsedCount() + 1);
        dailyUsageRepository.save(usage);
    }
    
    @Transactional
    public void incrementAdUnlockedUsage(User user) {
        DailyUsage usage = getOrCreateDailyUsage(user);
        usage.setAdUnlockedCount(usage.getAdUnlockedCount() + 1);
        dailyUsageRepository.save(usage);
    }
    
    @Transactional
    public int getRemainingCount(User user) {
        DailyUsage usage = getOrCreateDailyUsage(user);
        int totalUsed = usage.getFreeUsedCount() + usage.getAdUnlockedCount();
        return Math.max(0, dailyLimit - totalUsed);
    }
    
    public int getDailyLimit() {
        return dailyLimit;
    }
}