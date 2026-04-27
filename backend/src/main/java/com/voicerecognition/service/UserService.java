package com.voicerecognition.service;

import com.voicerecognition.entity.User;
import com.voicerecognition.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> findByOpenId(String openId) {
        return userRepository.findByOpenId(openId);
    }
    
    @Transactional
    public User createOrUpdateUser(String openId, String nickname, String avatarUrl) {
        Optional<User> existingUser = userRepository.findByOpenId(openId);
        
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            if (nickname != null) {
                user.setNickname(nickname);
            }
            if (avatarUrl != null) {
                user.setAvatarUrl(avatarUrl);
            }
            return userRepository.save(user);
        } else {
            User newUser = new User();
            newUser.setOpenId(openId);
            newUser.setNickname(nickname);
            newUser.setAvatarUrl(avatarUrl);
            return userRepository.save(newUser);
        }
    }
}