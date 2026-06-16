package com.ruoyi.web.controller.campus;

import com.campuseats.business.chat.domain.CeChatMessage;
import com.campuseats.business.chat.service.CeChatMessageService;
import com.campuseats.business.chat.ws.ChatWebSocketHandler;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/campus/chat")
public class CampusChatController extends BaseController {

    @Autowired
    private CeChatMessageService chatMessageService;

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @GetMapping("/{orderId}/messages")
    @PreAuthorize("@ss.hasPermi('campus:order:query')")
    public AjaxResult messages(@PathVariable Long orderId) {
        List<CeChatMessage> messages = chatMessageService.getMessagesByOrderId(orderId);
        return success(messages);
    }

    @PostMapping("/{orderId}/send")
    @PreAuthorize("@ss.hasPermi('campus:order:query')")
    public AjaxResult send(@PathVariable Long orderId, @RequestBody Map<String, String> body) {
        String content = body.get("content");
        if (content == null || content.trim().isEmpty()) {
            return error("消息内容不能为空");
        }
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        chatWebSocketHandler.broadcastViaRest(orderId, userId, "ADMIN", username, content.trim());
        return success("发送成功");
    }
}
