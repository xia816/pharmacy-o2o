package com.sky.mapper;

import com.sky.entity.AiChatMessage;
import com.sky.entity.AiChatSession;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AiChatMapper {

    @Insert("insert into ai_chat_session(user_id, status, create_time, update_time) " +
            "values(#{userId}, 1, now(), now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertSession(AiChatSession session);

    @Select("select * from ai_chat_session where id = #{id}")
    AiChatSession getSession(@Param("id") Long id);

    @Update("update ai_chat_session set status = #{status}, transfer_reason = #{reason}, update_time = now() " +
            "where id = #{id}")
    void updateSession(@Param("id") Long id, @Param("status") Integer status, @Param("reason") String reason);

    @Insert("insert into ai_chat_message(session_id, role, content, intent, create_time) " +
            "values(#{sessionId}, #{role}, #{content}, #{intent}, now())")
    void insertMessage(AiChatMessage msg);

    @Select("select * from ai_chat_message where session_id = #{sessionId} order by id")
    List<AiChatMessage> listMessages(@Param("sessionId") Long sessionId);
}
