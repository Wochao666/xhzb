package com.xhzb.nursing.service;

import com.xhzb.nursing.domain.vo.MessageVo;

import java.util.List;

public interface IChatHistoryService {
    /**
     * 获取会话id记录列表
     * @return
     */
    List<String> getChatHistoryList();

    /**
     * 获取会话记录列表
     * @param chatId
     * @return
     */
    List<MessageVo> getByChatId(String chatId);

    /**
     * 删除会话 以及 聊天信息
     * @param chatId
     */
    void deleteChatHistory(String chatId);

    /**
     * 保存会话
     * @param chatId
     */
    void saveChatHistory(String chatId);
}