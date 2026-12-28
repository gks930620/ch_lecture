package com.example.market.chat;

import com.example.market.chat.dto.ChatMessageDTO;
import com.example.market.chat.dto.ChatMessageResponse;
import com.example.market.chat.dto.ChatRoomResponse;
import com.example.market.item.ItemEntity;
import com.example.market.item.ItemRepository;
import com.example.market.user.UserEntity;
import com.example.market.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 채팅 서비스 — 채팅방 재사용/생성, 내 채팅방 목록, 메시지 저장
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    /**
     * 채팅방 재사용 또는 생성 (스펙: 같은 물품 + 같은 두 사람이면 기존 방 재사용)
     *
     * @param itemId  물품 ID
     * @param buyerId 구매 희망자(현재 로그인 사용자) ID
     * @return 입장할 채팅방 ID
     */
    @Transactional
    public Long getOrCreateRoom(Long itemId, Long buyerId) {
        ItemEntity item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 물품입니다. id=" + itemId));

        // 자기 물품에는 채팅 불가
        if (item.isSeller(buyerId)) {
            throw new IllegalStateException("내 물품에는 채팅을 걸 수 없습니다.");
        }

        // 기존 방이 있으면 재사용
        return chatRoomRepository.findByItemIdAndBuyerId(itemId, buyerId)
                .map(ChatRoomEntity::getId)
                .orElseGet(() -> {
                    UserEntity buyer = userRepository.findById(buyerId)
                            .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
                    ChatRoomEntity room = ChatRoomEntity.builder()
                            .item(item)
                            .buyer(buyer)
                            .seller(item.getSeller())
                            .build();
                    return chatRoomRepository.save(room).getId();
                });
    }

    /** 내가 참여한 채팅방 목록 */
    public List<ChatRoomResponse> getMyRooms(Long userId) {
        return chatRoomRepository.findByBuyerIdOrSellerIdOrderByIdDesc(userId, userId)
                .stream()
                .map(room -> ChatRoomResponse.of(room, userId))
                .toList();
    }

    /**
     * 채팅방 입장 정보 조회 — 참여자(구매자/판매자)만 입장 가능
     */
    public ChatRoomResponse getRoom(Long roomId, Long userId) {
        ChatRoomEntity room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 채팅방입니다. id=" + roomId));
        if (!room.isParticipant(userId)) {
            throw new IllegalStateException("이 채팅방의 참여자가 아닙니다.");
        }
        return ChatRoomResponse.of(room, userId);
    }

    /** 이 채팅방의 참여자(구매자/판매자)인지 — STOMP 구독·전송 시점의 인가 확인용 */
    public boolean isParticipant(Long roomId, Long userId) {
        return roomId != null && chatRoomRepository.findById(roomId)
                .map(room -> room.isParticipant(userId))
                .orElse(false);
    }

    /** 채팅방의 이전 대화 이력 */
    public List<ChatMessageResponse> getMessages(Long roomId) {
        return chatMessageRepository.findByRoomIdOrderByIdAsc(roomId)
                .stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    /** STOMP로 받은 메시지를 DB에 저장 (다시 들어와도 대화가 남도록) */
    @Transactional
    public void saveMessage(ChatMessageDTO dto) {
        ChatRoomEntity room = chatRoomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 채팅방입니다. id=" + dto.getRoomId()));
        chatMessageRepository.save(ChatMessageEntity.builder()
                .room(room)
                .senderNickname(dto.getSender())
                .message(dto.getMessage())
                .build());
    }
}
