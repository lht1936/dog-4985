package com.voicerecognition.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_usages", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "usageDate"})
})
public class DailyUsage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private LocalDate usageDate;
    
    private int freeUsedCount;
    
    private int adUnlockedCount;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (usageDate == null) {
            usageDate = LocalDate.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public LocalDate getUsageDate() {
        return usageDate;
    }
    
    public void setUsageDate(LocalDate usageDate) {
        this.usageDate = usageDate;
    }
    
    public int getFreeUsedCount() {
        return freeUsedCount;
    }
    
    public void setFreeUsedCount(int freeUsedCount) {
        this.freeUsedCount = freeUsedCount;
    }
    
    public int getAdUnlockedCount() {
        return adUnlockedCount;
    }
    
    public void setAdUnlockedCount(int adUnlockedCount) {
        this.adUnlockedCount = adUnlockedCount;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}