package com.voicerecognition.controller;

import com.voicerecognition.dto.Result;
import com.voicerecognition.dto.UsageInfo;
import com.voicerecognition.entity.RecognitionRecord;
import com.voicerecognition.entity.User;
import com.voicerecognition.service.RecognitionService;
import com.voicerecognition.service.UsageService;
import com.voicerecognition.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/recognition")
public class RecognitionController {
    
    private static final Logger logger = LoggerFactory.getLogger(RecognitionController.class);
    
    @Autowired
    private RecognitionService recognitionService;
    
    @Autowired
    private UsageService usageService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/upload")
    public Result<Map<String, Object>> uploadAndRecognize(
            @AuthenticationPrincipal Long userId,
            @RequestParam("audio") MultipartFile audioFile,
            @RequestParam(value = "isAdUnlocked", defaultValue = "false") boolean isAdUnlocked) {
        
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        if (audioFile == null || audioFile.isEmpty()) {
            return Result.error("音频文件不能为空");
        }
        
        try {
            User user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            RecognitionRecord record = recognitionService.processRecognition(user, audioFile, isAdUnlocked);
            
            Map<String, Object> result = new HashMap<>();
            result.put("id", record.getId());
            result.put("text", record.getRecognizedText());
            result.put("status", record.getStatus());
            result.put("createTime", record.getCreateTime());
            
            if ("FAILED".equals(record.getStatus())) {
                result.put("errorMessage", record.getErrorMessage());
            }
            
            return Result.success("识别完成", result);
            
        } catch (Exception e) {
            logger.error("Recognition failed", e);
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/history")
    public Result<Page<Map<String, Object>>> getHistory(
            @AuthenticationPrincipal Long userId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        Page<RecognitionRecord> records = recognitionService.getUserHistory(userId, page, size);
        
        Page<Map<String, Object>> result = records.map(record -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", record.getId());
            map.put("text", record.getRecognizedText());
            map.put("status", record.getStatus());
            map.put("createTime", record.getCreateTime());
            return map;
        });
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getRecord(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        try {
            RecognitionRecord record = recognitionService.getRecordById(id, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("id", record.getId());
            result.put("text", record.getRecognizedText());
            result.put("status", record.getStatus());
            result.put("createTime", record.getCreateTime());
            result.put("audioFileName", record.getAudioFileName());
            
            return Result.success(result);
            
        } catch (Exception e) {
            logger.error("Get record failed", e);
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/usage")
    public Result<UsageInfo> getUsage(@AuthenticationPrincipal Long userId) {
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        try {
            User user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            UsageInfo usageInfo = new UsageInfo();
            usageInfo.setFreeUsedCount(usageService.getOrCreateDailyUsage(user).getFreeUsedCount());
            usageInfo.setFreeTotalCount(usageService.getDailyLimit());
            usageInfo.setAdUnlockedCount(usageService.getOrCreateDailyUsage(user).getAdUnlockedCount());
            usageInfo.setCanUse(usageService.canUseRecognition(user));
            usageInfo.setRemainingCount(usageService.getRemainingCount(user));
            
            return Result.success(usageInfo);
            
        } catch (Exception e) {
            logger.error("Get usage failed", e);
            return Result.error(e.getMessage());
        }
    }
}