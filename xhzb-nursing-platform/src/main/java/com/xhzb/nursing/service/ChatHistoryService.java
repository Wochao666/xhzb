package com.xhzb.nursing.service;

import java.util.List;

public interface ChatHistoryService {
    /**
     * 获取聊天历史
     * @param userId
     * @return
     */
    List<String> getChatHistory();
    /**
     * 保存聊天历史
     * @param userId
     * @param chatId
     */
    public void save(String userId,String chatId);

    String getHistory(String chatId);
}
