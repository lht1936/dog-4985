package com.voicerecognition.dto;

public class UsageInfo {
    
    private int freeUsedCount;
    private int freeTotalCount;
    private int adUnlockedCount;
    private boolean canUse;
    private int remainingCount;
    
    // Getters and Setters
    public int getFreeUsedCount() {
        return freeUsedCount;
    }
    
    public void setFreeUsedCount(int freeUsedCount) {
        this.freeUsedCount = freeUsedCount;
    }
    
    public int getFreeTotalCount() {
        return freeTotalCount;
    }
    
    public void setFreeTotalCount(int freeTotalCount) {
        this.freeTotalCount = freeTotalCount;
    }
    
    public int getAdUnlockedCount() {
        return adUnlockedCount;
    }
    
    public void setAdUnlockedCount(int adUnlockedCount) {
        this.adUnlockedCount = adUnlockedCount;
    }
    
    public boolean isCanUse() {
        return canUse;
    }
    
    public void setCanUse(boolean canUse) {
        this.canUse = canUse;
    }
    
    public int getRemainingCount() {
        return remainingCount;
    }
    
    public void setRemainingCount(int remainingCount) {
        this.remainingCount = remainingCount;
    }
}