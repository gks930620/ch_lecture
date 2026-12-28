package com.ch.basic.chat;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** 없는 채팅방 → 404 (처리하지 않은 예외는 500이 되므로 상태 코드를 지정해 둔다) */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ChatRoomNotFoundException extends RuntimeException {

    public ChatRoomNotFoundException(Long roomId) {
        super("존재하지 않는 채팅방입니다. id=" + roomId);
    }
}
