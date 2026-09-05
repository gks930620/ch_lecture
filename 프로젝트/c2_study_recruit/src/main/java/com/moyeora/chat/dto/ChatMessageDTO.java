package com.moyeora.chat.dto;

import lombok.*;

/**
 * 채팅 메시지 DTO (STOMP 전송/수신용)
 *
 * DB에 저장하지 않고 STOMP로 실시간으로만 교환된다.
 *
 * type별 동작:
 *   - ENTER: "○○님이 입장했습니다"로 변환 후 브로드캐스트
 *   - TALK:  sender + message 그대로 브로드캐스트
 *   - LEAVE: "○○님이 퇴장했습니다"로 변환 후 브로드캐스트
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageDTO {

    public enum MessageType {
        ENTER, TALK, LEAVE
    }

    private MessageType type;
    private Long studyId;      // 스터디 ID = 채팅방 ID (스터디 하나당 채팅방 하나)
    private String sender;     // 발신자 닉네임
    private String message;
}
