package com.chat.stomp.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** 없는 채팅방 → 404 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class RoomNotFoundException extends RuntimeException {

    public RoomNotFoundException(Long roomId) {
        super("존재하지 않는 방입니다. id=" + roomId);
    }
}
