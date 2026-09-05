package com.vote.vote.controller;

import com.vote.security.model.CustomUserAccount;
import com.vote.vote.dto.BallotCreateDTO;
import com.vote.vote.dto.VoteCreateDTO;
import com.vote.vote.dto.VoteResultDTO;
import com.vote.vote.service.VoteService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;
    // 채팅 강의에선 이걸로 채팅 메시지를 방에 뿌렸다. 여기선 "최신 집계"를 뿌린다 — 용도만 다를 뿐 같은 도구.
    private final SimpMessagingTemplate messagingTemplate;

    // 투표 만들기 (로그인 필요 — SecurityConfig에서 authenticated)
    @PostMapping("/votes")
    public VoteResultDTO create(@Valid @RequestBody VoteCreateDTO dto,
        @AuthenticationPrincipal CustomUserAccount user) {
        return voteService.create(dto, user.getUsername());
    }

    // 투표 조회 (공유 링크용 — 비로그인 허용, key는 id 또는 짧은 코드)
    // ★ 패턴: 새로 접속한 사람은 이 REST로 "현재까지의 집계"를 먼저 받고,
    //         이후의 변화는 /topic/vote/{id} 구독(WebSocket)으로 받는다.
    //         WebSocket은 "구독한 뒤의 일"만 알려주기 때문에 초기 상태는 REST가 담당해야 한다.
    @GetMapping("/votes/{key}")
    public VoteResultDTO get(@PathVariable String key) {
        return voteService.get(key);
    }

    // 투표 참여 (비로그인 허용 — body의 voterUuid로 1브라우저 1회 판별)
    @PostMapping("/votes/{voteId}/ballots")
    public VoteResultDTO participate(@PathVariable Long voteId,
        @Valid @RequestBody BallotCreateDTO dto) {
        VoteResultDTO result = voteService.participate(voteId, dto);
        // 참여가 반영된 최신 집계를 이 투표를 보고 있는 모든 사람에게 브로드캐스트
        // → 결과 화면은 새로고침 없이 막대그래프가 갱신된다
        messagingTemplate.convertAndSend("/topic/vote/" + voteId, result);
        return result;
    }

    // 마감 (만든 사람만 — 소유자 확인은 서비스에서)
    @PostMapping("/votes/{voteId}/close")
    public VoteResultDTO close(@PathVariable Long voteId,
        @AuthenticationPrincipal CustomUserAccount user) {
        VoteResultDTO result = voteService.close(voteId, user.getUsername());
        // 마감 사실도 브로드캐스트 → 보고 있던 참여 화면이 즉시 "마감됨"으로 바뀐다
        messagingTemplate.convertAndSend("/topic/vote/" + voteId, result);
        return result;
    }

    // 내가 만든 투표 목록 (로그인 필요)
    @GetMapping("/my/votes")
    public List<VoteResultDTO> myVotes(@AuthenticationPrincipal CustomUserAccount user) {
        return voteService.myVotes(user.getUsername());
    }
}
