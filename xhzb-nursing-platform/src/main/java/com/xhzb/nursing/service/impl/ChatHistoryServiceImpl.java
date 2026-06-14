package com.xhzb.nursing.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.service.ChatHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ChatHistoryServiceImpl implements ChatHistoryService {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    private static final String HISTORY_PREFIX = "chat_history:";

    /**
     * 获取登录用户会话历史列表
     * ctrl+i 快速重写方法
     * @return
     */
    @Override
    public List<String> getChatHistory() {
        // 获取当前登录用户ID
        Long userId = SecurityUtils.getUserId();
        //1.从redis中获取登录用户的会话set数据
        List<String> historyList = (List<String>) redisTemplate.opsForSet().members(HISTORY_PREFIX + userId);
        //判空
        if(CollectionUtils.isEmpty(historyList)){
            return null;
        }
        // //3.不为空，将Set<String> 排序后转换成List<String>
        List<String> list=historyList.stream()
                .sorted()//默认字符串升序排序
                .toList();
        return list;
    }
    /**
     * 保存聊天历史
     * @param userId
     * @param chatId
     */
    @Override
    public void save(String userId, String chatId) {
        redisTemplate.opsForSet().add(HISTORY_PREFIX+userId,chatId);
    }

    @Override
    public String getHistory(String chatId) {
        return "";
    }
}
