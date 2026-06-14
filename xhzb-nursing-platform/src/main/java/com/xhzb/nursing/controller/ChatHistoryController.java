package com.xhzb.nursing.controller;

import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.nursing.service.ChatHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
/**
 * @Description ChatHistoryController
 * @Author songyu
 * @Date 2026-07-19
 */
@RequestMapping("/ai")
@RestController
public class ChatHistoryController extends BaseController {
    @Autowired
    private ChatHistoryService chatHistoryService;

    @GetMapping("/chatHistory")
    public AjaxResult history() {
        //调用业务层获取登录用户会话列表
        List<String> list=chatHistoryService.getChatHistory();
        return success(list);
    }
    @GetMapping("/history/{chatId}")
    public AjaxResult getHistory(@PathVariable String chatId){
        return success(chatHistoryService.getHistory(chatId));
    }
}
