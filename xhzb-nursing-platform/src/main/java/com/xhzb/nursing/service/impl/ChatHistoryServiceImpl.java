package com.xhzb.nursing.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.domain.vo.MessageVo;
import com.xhzb.nursing.service.IChatHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChatHistoryServiceImpl implements IChatHistoryService {

    private static final String CHAT_HISTORY_PREFIX = "chat:history:";

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private RedisChatMemoryService redisChatMemoryService;

    @Override
    public List<String> getChatHistoryList() {
        //1. 获取当前登录的用户id
        Long userId = SecurityUtils.getUserId();
        //2. 根据当前用户id 获取会话id ==> 存到set 集合中，key:key前缀+userid value:会话id集合（set集合）
        Set<String> chatIdSet = redisTemplate.opsForSet().members(CHAT_HISTORY_PREFIX + userId);
        //3. 判空
        if (CollectionUtil.isEmpty(chatIdSet)) {
            return List.of();
        }
        //4. 排序后从set转成list
        return chatIdSet.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageVo> getByChatId(String chatId) {
        //1. 根据会话id获取会话记录
        List<Message> messages = redisChatMemoryService.get(chatId);
        //2. 判空
        if (CollectionUtil.isEmpty(messages)) {
            return List.of();
        }
        //3. 转换为MessageVo对象
        return messages.stream()
                .map(message -> new MessageVo(
                        // getMessageType() -》 MessageType 枚举值，getValue() 获取枚举值对应的字符串
                        message.getMessageType().getValue(),
                        message.getText()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteChatHistory(String chatId) {
        //0. 获取当前登录的用户id
        Long userId = SecurityUtils.getUserId();
        //1. 删除会话记录
        redisTemplate.opsForSet().remove(CHAT_HISTORY_PREFIX + userId, chatId);
        //2. 删除根据chatId聊天记录
        redisChatMemoryService.clear(chatId);
    }
    //保存会话记录
    @Override
    public void saveChatHistory(String chatId) {
        //1. 获取当前的登录用户id
        Long userId = SecurityUtils.getUserId();
        // 2. 每当有会话生成，那往set集合添加chatId
        redisTemplate.opsForSet().add(CHAT_HISTORY_PREFIX + userId, chatId);
    }
}