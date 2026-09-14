package com.xhzb.nursing.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class MessageVo {
    // 消息类型 system user assistant tool
    private String role;
    // 内容
    private String content;
}
