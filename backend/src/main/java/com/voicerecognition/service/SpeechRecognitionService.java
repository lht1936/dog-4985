package com.voicerecognition.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baidu.aip.speech.AipSpeech;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.nio.file.Path;

@Service
public class SpeechRecognitionService {
    
    private static final Logger logger = LoggerFactory.getLogger(SpeechRecognitionService.class);
    
    @Value("${baidu.speech.appid:}")
    private String appId;
    
    @Value("${baidu.speech.apikey:}")
    private String apiKey;
    
    @Value("${baidu.speech.secretkey:}")
    private String secretKey;
    
    private AipSpeech client;
    
    @PostConstruct
    public void init() {
        if (appId != null && !appId.isEmpty()) {
            client = new AipSpeech(appId, apiKey, secretKey);
            client.setConnectionTimeoutInMillis(2000);
            client.setSocketTimeoutInMillis(60000);
        }
    }
    
    public String recognize(Path audioPath) {
        return recognize(audioPath, "pcm", 16000);
    }
    
    public String recognize(Path audioPath, String format, int rate) {
        if (client == null) {
            logger.warn("Baidu Speech API not configured, returning mock result");
            return generateMockResult();
        }
        
        try {
            JSONObject response = client.asr(audioPath.toString(), format, rate, null);
            
            if (response.containsKey("result")) {
                JSONArray result = response.getJSONArray("result");
                if (result != null && !result.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < result.size(); i++) {
                        sb.append(result.getString(i));
                    }
                    return sb.toString();
                }
            }
            
            String errMsg = response.getString("err_msg");
            logger.error("Speech recognition failed: {}", errMsg);
            throw new RuntimeException("语音识别失败: " + errMsg);
            
        } catch (Exception e) {
            logger.error("Speech recognition error", e);
            throw new RuntimeException("语音识别服务异常", e);
        }
    }
    
    private String generateMockResult() {
        String[] mockResults = {
            "这是一个测试音频，语音识别功能正常。",
            "今天天气真好，适合出去走走。",
            "语音识别技术正在快速发展。",
            "人工智能改变了我们的生活方式。",
            "学习新技术是一件很有意义的事情。"
        };
        int index = (int) (Math.random() * mockResults.length);
        return mockResults[index];
    }
}