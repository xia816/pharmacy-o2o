package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.dto.AiChatDTO;
import com.sky.entity.AiChatMessage;
import com.sky.result.Result;
import com.sky.service.AiChatService;
import com.sky.vo.AiChatVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("userAiChatController")
@RequestMapping("/user/ai")
@Slf4j
@Api(tags = "C端-AI客服接口")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @PostMapping("/chat")
    @ApiOperation("提问（首次不传 sessionId）")
    public Result<AiChatVO> chat(@RequestBody AiChatDTO dto) {
        Long userId = BaseContext.getCurrentId();
        log.info("AI 咨询：userId={}, question={}", userId, dto.getQuestion());
        return Result.success(aiChatService.chat(userId, dto));
    }

    @GetMapping("/session/{id}/messages")
    @ApiOperation("历史消息")
    public Result<List<AiChatMessage>> messages(@PathVariable Long id) {
        return Result.success(aiChatService.history(BaseContext.getCurrentId(), id));
    }

    @PostMapping("/transfer")
    @ApiOperation("转人工")
    public Result transfer(@RequestParam Long sessionId, @RequestParam(required = false) String reason) {
        aiChatService.transfer(BaseContext.getCurrentId(), sessionId, reason);
        return Result.success();
    }
}
