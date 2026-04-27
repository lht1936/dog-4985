package com.voicerecognition.repository;

import com.voicerecognition.entity.RecognitionRecord;
import com.voicerecognition.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecognitionRecordRepository extends JpaRepository<RecognitionRecord, Long> {
    
    List<RecognitionRecord> findByUserOrderByCreateTimeDesc(User user);
    
    Page<RecognitionRecord> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
    
    Optional<RecognitionRecord> findByIdAndUserId(Long id, Long userId);
}