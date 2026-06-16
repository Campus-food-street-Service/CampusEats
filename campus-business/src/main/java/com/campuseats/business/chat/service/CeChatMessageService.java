package com.campuseats.business.chat.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.chat.domain.CeChatMessage;
import com.campuseats.business.chat.mapper.CeChatMessageMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CeChatMessageService extends ServiceImpl<CeChatMessageMapper, CeChatMessage> {

    public List<CeChatMessage> getMessagesByOrderId(Long orderId) {
        return baseMapper.selectByOrderId(orderId);
    }
}
