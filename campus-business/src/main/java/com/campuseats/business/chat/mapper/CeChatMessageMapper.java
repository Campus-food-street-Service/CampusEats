package com.campuseats.business.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.chat.domain.CeChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 聊天消息 Mapper
 */
@Mapper
public interface CeChatMessageMapper extends BaseMapper<CeChatMessage> {

    /**
     * 根据订单ID查询聊天记录，按时间升序
     */
    @Select("SELECT * FROM ce_chat_message WHERE order_id = #{orderId} ORDER BY create_time ASC")
    List<CeChatMessage> selectByOrderId(@Param("orderId") Long orderId);
}
