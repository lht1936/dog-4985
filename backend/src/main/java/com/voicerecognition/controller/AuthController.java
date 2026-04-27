package com.voicerecognition.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.voicerecognition.dto.LoginRequest;
import com.voicerecognition.dto.Result;
import com.voicerecognition.dto.UserInfo;
import com.voicerecognition.entity.User;
import com.voicerecognition.service.UserService;
import com.voicerecognition.util.JwtTokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    
    @Value("${wechat.appid:}")
    private String appId;
    
    @Value("${wechat.secret:}")
    private String secret;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @PostMapping("/login")
    public Result<UserInfo> login(@RequestBody LoginRequest request) {
        String code = request.getCode();
        
        if (code == null || code.isEmpty()) {
            return Result.error("登录凭证不能为空");
        }
        
        String openId;
        
        if (appId == null || appId.isEmpty() || secret == null || secret.isEmpty()) {
            logger.warn("WeChat appid or secret not configured, using mock openid");
            openId = "mock_openid_" + System.currentTimeMillis();
        } else {
            openId = getOpenIdFromWeChat(code);
            if (openId == null) {
                return Result.error("微信登录失败");
            }
        }
        
        User user = userService.createOrUpdateUser(openId, request.getNickname(), request.getAvatarUrl());
        
        String token = jwtTokenUtil.generateToken(user.getId());
        
        UserInfo userInfo = new UserInfo();
        userInfo.setId(user.getId());
        userInfo.setNickname(user.getNickname());
        userInfo.setAvatarUrl(user.getAvatarUrl());
        userInfo.setToken(token);
        
        return Result.success("登录成功", userInfo);
    }
    
    private String getOpenIdFromWeChat(String code) {
        try {
            String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, secret, code
            );
            
            String response = restTemplate.getForObject(url, String.class);
            logger.info("WeChat login response: {}", response);
            
            JSONObject json = JSON.parseObject(response);
            
            if (json.containsKey("openid")) {
                return json.getString("openid");
            } else {
                logger.error("Failed to get openid: {}", response);
                return null;
            }
            
        } catch (Exception e) {
            logger.error("WeChat login error", e);
            return null;
        }
    }
}