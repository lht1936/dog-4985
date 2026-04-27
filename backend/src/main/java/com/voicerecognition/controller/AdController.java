package com.voicerecognition.controller;

import com.voicerecognition.dto.AdConfig;
import com.voicerecognition.dto.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ad")
public class AdController {
    
    private static final Logger logger = LoggerFactory.getLogger(AdController.class);
    
    @Value("${ad.enabled:true}")
    private boolean adEnabled;
    
    @Value("${ad.image.url:}")
    private String adImageUrl;
    
    @Value("${ad.link.url:}")
    private String adLinkUrl;
    
    @GetMapping("/config")
    public Result<AdConfig> getAdConfig() {
        AdConfig config = new AdConfig();
        config.setEnabled(adEnabled);
        config.setImageUrl(adImageUrl);
        config.setLinkUrl(adLinkUrl);
        
        if (adImageUrl == null || adImageUrl.isEmpty()) {
            config.setPlaceholderText("广告位占位符");
        }
        
        return Result.success(config);
    }
    
    @PostMapping("/watch")
    public Result<String> watchAd() {
        logger.info("User watched ad");
        return Result.success("观看广告成功，已获得额外识别次数");
    }
}