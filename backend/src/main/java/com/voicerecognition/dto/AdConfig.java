package com.voicerecognition.dto;

public class AdConfig {
    
    private boolean enabled;
    private String imageUrl;
    private String linkUrl;
    private String placeholderText;
    
    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getLinkUrl() {
        return linkUrl;
    }
    
    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }
    
    public String getPlaceholderText() {
        return placeholderText;
    }
    
    public void setPlaceholderText(String placeholderText) {
        this.placeholderText = placeholderText;
    }
}