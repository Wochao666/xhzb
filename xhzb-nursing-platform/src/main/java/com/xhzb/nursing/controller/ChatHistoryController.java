package com.xhzb.nursing.controller;


import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.nursing.domain.vo.MessageVo;
import com.xhzb.nursing.service.IChatHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai/history")
public class ChatHistoryController extends BaseController {

    @Autowired
    private IChatHistoryService chatHistoryService;

    @GetMapping
    public AjaxResult getChatHistoryList() {
        // 获取会话记录列表
        List<String> chatIdList = chatHistoryService.getChatHistoryList();
        return AjaxResult.success(chatIdList);
    }

    @GetMapping("/{chatId}")
    public AjaxResult getByChatId(@PathVariable String chatId) {
        List<MessageVo> messageVoList = chatHistoryService.getByChatId(chatId);
        return AjaxResult.success(messageVoList);
    }


    @DeleteMapping("/{chatId}")
    public AjaxResult deleteChatHistory(@PathVariable String chatId){
        // 删除会话 以及 聊天信息
        chatHistoryService.deleteChatHistory(chatId);
        return AjaxResult.success();

    }
}