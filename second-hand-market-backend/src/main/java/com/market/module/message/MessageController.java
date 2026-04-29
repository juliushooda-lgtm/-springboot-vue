package com.market.module.message;

import com.market.common.result.Result;
import com.market.common.utils.JwtUtil;
import com.market.module.message.entity.Message;
import com.market.module.message.mapper.MessageMapper;
import com.market.module.user.entity.User;
import com.market.module.user.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    private Long getUserId(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) return 1L;
        Long uid = jwtUtil.getUserIdFromToken(auth.substring(7));
        return uid != null ? uid : 1L;
    }

    /** 会话列表 */
    @GetMapping("/conversations")
    public Result<List<Map<String, Object>>> getConversations(HttpServletRequest request) {
        Long userId = getUserId(request);
        List<Map<String, Object>> list = messageMapper.selectConversations(userId);
        // 标记每条会话的对方信息
        list.forEach(m -> {
            Long fromId = ((Number) m.get("from_user_id")).longValue();
            Long toId = ((Number) m.get("to_user_id")).longValue();
            Long peerId = fromId.equals(userId) ? toId : fromId;
            m.put("peerId", peerId);
            m.put("isMine", fromId.equals(userId));
        });
        return Result.success(list);
    }

    /** 聊天记录 */
    @GetMapping("/{peerId}")
    public Result<List<Map<String, Object>>> getMessages(@PathVariable Long peerId, HttpServletRequest request) {
        Long userId = getUserId(request);
        // 标记已读
        messageMapper.markRead(userId, peerId);
        List<Map<String, Object>> list = messageMapper.selectMessages(userId, peerId);
        list.forEach(m -> {
            Long fromId = ((Number) m.get("from_user_id")).longValue();
            m.put("isMine", fromId.equals(userId));
        });
        return Result.success(list);
    }

    /** 发送消息 */
    @PostMapping("/{peerId}")
    public Result<Map<String, Object>> sendMessage(@PathVariable Long peerId,
                                                    @RequestBody Map<String, Object> body,
                                                    HttpServletRequest request) {
        Long userId = getUserId(request);
        String content = (String) body.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.success(null);
        }

        Message msg = new Message();
        msg.setFromUserId(userId);
        msg.setToUserId(peerId);
        msg.setContent(content.trim());
        msg.setType(1);
        msg.setIsRead(0);
        msg.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(msg);

        // 返回带用户信息的消息
        User me = userMapper.selectById(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("id", msg.getId());
        result.put("from_user_id", userId);
        result.put("to_user_id", peerId);
        result.put("content", content.trim());
        result.put("created_at", msg.getCreatedAt());
        result.put("from_nickname", me != null ? me.getNickname() : "");
        result.put("from_avatar", me != null ? me.getAvatar() : "");
        result.put("isMine", true);
        return Result.success(result);
    }

    /** 获取对方用户信息 */
    @GetMapping("/user/{peerId}")
    public Result<Map<String, Object>> getPeerInfo(@PathVariable Long peerId) {
        User user = userMapper.selectById(peerId);
        if (user == null) return Result.success(null);
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("nickname", user.getNickname());
        info.put("avatar", user.getAvatar());
        info.put("creditScore", user.getCreditScore());
        return Result.success(info);
    }

    /** 未读消息数 */
    @GetMapping("/unread")
    public Result<Integer> getUnreadCount(HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(messageMapper.countUnread(userId));
    }
}
