package com.sky.service;

import com.sky.dto.AiChatDTO;
import com.sky.entity.AiChatMessage;
import com.sky.vo.AiChatVO;

import java.util.List;

public interface AiChatService {

    AiChatVO chat(Long userId, AiChatDTO dto);

    List<AiChatMessage> history(Long userId, Long sessionId);

    void transfer(Long userId, Long sessionId, String reason);
}
