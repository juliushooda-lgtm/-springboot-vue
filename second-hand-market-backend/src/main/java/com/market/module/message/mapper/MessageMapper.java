package com.market.module.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.market.module.message.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /** 获取会话列表（每个对话只取最新一条） */
    @Select("""
        SELECT m.*, 
               u.nickname as peer_nickname, u.avatar as peer_avatar
        FROM message m
        JOIN user u ON u.id = CASE 
            WHEN m.from_user_id = #{userId} THEN m.to_user_id 
            ELSE m.from_user_id END
        WHERE (m.from_user_id = #{userId} OR m.to_user_id = #{userId})
          AND m.deleted = 0
          AND m.id = (
            SELECT MAX(m2.id) FROM message m2
            WHERE m2.deleted = 0
              AND ((m2.from_user_id = #{userId} AND m2.to_user_id = CASE 
                    WHEN m.from_user_id = #{userId} THEN m.to_user_id 
                    ELSE m.from_user_id END)
                OR (m2.to_user_id = #{userId} AND m2.from_user_id = CASE 
                    WHEN m.from_user_id = #{userId} THEN m.to_user_id 
                    ELSE m.from_user_id END))
          )
        ORDER BY m.created_at DESC
        LIMIT 50
    """)
    List<Map<String, Object>> selectConversations(@Param("userId") Long userId);

    /** 获取两人之间的聊天记录 */
    @Select("""
        SELECT m.*, u.nickname as from_nickname, u.avatar as from_avatar
        FROM message m
        JOIN user u ON u.id = m.from_user_id
        WHERE ((m.from_user_id = #{userId} AND m.to_user_id = #{peerId})
            OR (m.from_user_id = #{peerId} AND m.to_user_id = #{userId}))
          AND m.deleted = 0
        ORDER BY m.created_at ASC
        LIMIT 100
    """)
    List<Map<String, Object>> selectMessages(@Param("userId") Long userId, @Param("peerId") Long peerId);

    /** 标记已读 */
    @Update("UPDATE message SET is_read=1 WHERE from_user_id=#{peerId} AND to_user_id=#{userId} AND is_read=0")
    int markRead(@Param("userId") Long userId, @Param("peerId") Long peerId);

    /** 未读消息数 */
    @Select("SELECT COUNT(*) FROM message WHERE to_user_id=#{userId} AND is_read=0 AND deleted=0")
    int countUnread(@Param("userId") Long userId);
}
