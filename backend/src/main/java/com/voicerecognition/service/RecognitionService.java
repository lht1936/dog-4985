package com.voicerecognition.service;

import com.voicerecognition.entity.RecognitionRecord;
import com.voicerecognition.entity.User;
import com.voicerecognition.repository.RecognitionRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

@Service
public class RecognitionService {
    
    private static final Logger logger = LoggerFactory.getLogger(RecognitionService.class);
    
    @Autowired
    private RecognitionRecordRepository recognitionRecordRepository;
    
    @Autowired
    private AudioStorageService audioStorageService;
    
    @Autowired
    private SpeechRecognitionService speechRecognitionService;
    
    @Autowired
    private UsageService usageService;
    
    @Transactional
    public RecognitionRecord processRecognition(User user, MultipartFile audioFile, boolean isAdUnlocked) {
        if (!isAdUnlocked && !usageService.canUseRecognition(user)) {
            throw new RuntimeException("今日识别次数已用完，请观看广告获取更多机会");
        }
        
        RecognitionRecord record = new RecognitionRecord();
        record.setUser(user);
        record.setStatus("PROCESSING");
        
        try {
            String filename = audioStorageService.saveAudio(audioFile);
            record.setAudioFileName(filename);
            record.setAudioFilePath(audioStorageService.getAudioPath(filename).toString());
            
            record = recognitionRecordRepository.save(record);
            
            Path audioPath = audioStorageService.getAudioPath(filename);
            String recognizedText = speechRecognitionService.recognize(audioPath);
            
            record.setRecognizedText(recognizedText);
            record.setStatus("SUCCESS");
            
            if (isAdUnlocked) {
                usageService.incrementAdUnlockedUsage(user);
            } else {
                usageService.incrementFreeUsage(user);
            }
            
            return recognitionRecordRepository.save(record);
            
        } catch (Exception e) {
            logger.error("Recognition process failed", e);
            record.setStatus("FAILED");
            record.setErrorMessage(e.getMessage());
            return recognitionRecordRepository.save(record);
        }
    }
    
    public Page<RecognitionRecord> getUserHistory(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        return recognitionRecordRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable);
    }
    
    public RecognitionRecord getRecordById(Long id, Long userId) {
        return recognitionRecordRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
    }
}