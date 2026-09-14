package com.xhzb.nursing.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.xhzb.nursing.domain.vo.Msg;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RedisChatMemoryService implements ChatMemory {

    private static final String REDIS_KEY_PREFIX = "chat:memory:";

    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    /**
     * 要将我们历史数据存到redis中，这是对话信息，有顺序的
     * @param conversationId 会话id
     * @param messages 历史消息列表
     */
    @Override
    public void add(String conversationId, List<Message> messages) {
        // 0.判断一下这个列表是否为空 ，如果为空则返回不进行下面的操作
        if(CollectionUtil.isEmpty(messages)){
            return;
        }

        //1. messages 不是可以序列的，因此是不能存到redis，需要转
        //  List<Message> -》 List<Msg>
        List<Msg> msgList = messages.stream()
                // List<Message> -》 List<Msg>
                .map(e -> new Msg(e))
                .collect(Collectors.toList());

        //2. 将List<Msg>  -> List<String> 这个str是 msg json字符串
        List<String> msgStrList = msgList.stream()
                // List<Msg>  -> List<String>
                .map(e -> JSONUtil.toJsonStr(e))
                .collect(Collectors.toList());
        // 3.写入redis list ,会话id 作为key todo 回来看为什么用leftpullAll
        redisTemplate.opsForList().leftPushAll(REDIS_KEY_PREFIX + conversationId,msgStrList);
    }

    @Override
    public List<Message> get(String conversationId) {
        //1.从redis 根据 key 获取 消息
        List<String> strList = redisTemplate.opsForList()
                .range(REDIS_KEY_PREFIX + conversationId, 0, -1);
        // 2. 判空
        if(CollectionUtil.isEmpty(strList)){
            return List.of();
        }
        // 3. List<String> -> List<Message> ,并返回
        return strList.stream()
                // str -> JSONUtil.toBean(str,Msg.class) 这个方法可以将json字符串 -> 某个对象，某个对象的类型根据后面的class来指定
                .map(str -> JSONUtil.toBean(str,Msg.class))
                .sorted(Comparator.comparing(msg -> msg.getCreateTime()))
                // msg -> Message
                .map(msg -> msg.toMessage())
                .collect(Collectors.toList());
    }

    @Override
    public void clear(String conversationId) {
        // 直接从redis删除key就好了
        redisTemplate.delete(REDIS_KEY_PREFIX + conversationId);
    }
}