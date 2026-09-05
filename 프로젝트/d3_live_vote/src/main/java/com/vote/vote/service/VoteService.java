package com.vote.vote.service;

import com.vote.common.BusinessException;
import com.vote.security.entity.UserEntity;
import com.vote.security.repository.UserRepository;
import com.vote.vote.dto.BallotCreateDTO;
import com.vote.vote.dto.VoteCreateDTO;
import com.vote.vote.dto.VoteResultDTO;
import com.vote.vote.entity.BallotEntity;
import com.vote.vote.entity.VoteEntity;
import com.vote.vote.entity.VoteOptionEntity;
import com.vote.vote.repository.BallotRepository;
import com.vote.vote.repository.VoteRepository;
import java.security.SecureRandom;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final BallotRepository ballotRepository;
    private final UserRepository userRepository;

    private static final String CODE_CHARS = "abcdefghjkmnpqrstuvwxyz23456789"; // 헷갈리는 l,o,0,1 제외
    private static final SecureRandom RANDOM = new SecureRandom();

    // ===== 투표 만들기 (로그인 필요) =====
    @Transactional
    public VoteResultDTO create(VoteCreateDTO dto, String username) {
        UserEntity owner = userRepository.findByUsername(username);

        VoteEntity vote = new VoteEntity();
        vote.setQuestion(dto.getQuestion());
        vote.setOwner(owner);
        vote.setShareCode(generateShareCode());

        int order = 1;
        for (String text : dto.getOptions()) {  // 보기 개수(2~5)는 DTO의 @Size가 이미 검증
            VoteOptionEntity option = new VoteOptionEntity();
            option.setText(text);
            option.setDisplayOrder(order++);
            vote.addOption(option);  // cascade로 함께 저장
        }
        voteRepository.save(vote);
        return toResult(vote);
    }

    // 6자리 랜덤 코드. 이미 있으면 다시 뽑는다 (충돌 확률은 낮지만 확인은 해야 한다)
    private String generateShareCode() {
        while (true) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            }
            String code = sb.toString();
            if (!voteRepository.existsByShareCode(code)) {
                return code;
            }
        }
    }

    // ===== 투표 조회 (공유 링크용 — 비로그인 허용) =====
    // key는 숫자면 id, 아니면 짧은 코드(shareCode)로 찾는다.
    @Transactional(readOnly = true)
    public VoteResultDTO get(String key) {
        return toResult(findVoteByKey(key));
    }

    private VoteEntity findVoteByKey(String key) {
        if (key.matches("\\d+")) {
            return voteRepository.findById(Long.parseLong(key))
                .orElseThrow(() -> notFound());
        }
        return voteRepository.findByShareCode(key)
            .orElseThrow(() -> notFound());
    }

    private BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, "VOTE_NOT_FOUND", "투표를 찾을 수 없습니다.");
    }

    // ===== 투표 참여 (비로그인 허용) =====
    @Transactional
    public VoteResultDTO participate(Long voteId, BallotCreateDTO dto) {
        VoteEntity vote = voteRepository.findById(voteId).orElseThrow(() -> notFound());

        if (vote.isClosed()) {  // 마감된 투표는 참여 거절
            throw new BusinessException(HttpStatus.BAD_REQUEST, "VOTE_CLOSED", "이미 마감된 투표입니다.");
        }

        // 선택한 보기가 "이 투표의" 보기가 맞는지 확인 (다른 투표의 optionId를 보내는 조작 방지)
        VoteOptionEntity option = vote.getOptions().stream()
            .filter(o -> o.getId().equals(dto.getOptionId()))
            .findFirst()
            .orElseThrow(() -> new BusinessException(
                HttpStatus.BAD_REQUEST, "INVALID_OPTION", "이 투표에 없는 보기입니다."));

        // 중복 참여 확인 1차: 조회로 확인 (사용자에게 친절한 메시지를 주기 위해)
        if (ballotRepository.existsByVoteIdAndVoterUuid(voteId, dto.getVoterUuid())) {
            throw new BusinessException(HttpStatus.CONFLICT, "ALREADY_VOTED", "이미 참여한 투표입니다.");
        }

        BallotEntity ballot = new BallotEntity();
        ballot.setVote(vote);
        ballot.setOption(option);
        ballot.setVoterUuid(dto.getVoterUuid());
        try {
            // 중복 참여 확인 2차: DB 유니크 제약 (vote_id, voter_uuid).
            // 같은 uuid가 "동시에" 두 번 요청하면 1차 조회는 둘 다 통과할 수 있다.
            // 최후의 방어선은 항상 DB 제약이다.
            ballotRepository.saveAndFlush(ballot);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "ALREADY_VOTED", "이미 참여한 투표입니다.");
        }
        return toResult(vote);  // 이 결과를 컨트롤러가 /topic/vote/{id}로 브로드캐스트한다
    }

    // ===== 마감 (만든 사람만) =====
    @Transactional
    public VoteResultDTO close(Long voteId, String username) {
        VoteEntity vote = voteRepository.findById(voteId).orElseThrow(() -> notFound());

        if (vote.getOwner() == null || !vote.getOwner().getUsername().equals(username)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "NOT_OWNER", "내가 만든 투표만 마감할 수 있습니다.");
        }
        vote.setClosed(true);  // 더티체킹으로 UPDATE
        return toResult(vote);
    }

    // ===== 내가 만든 투표 목록 =====
    @Transactional(readOnly = true)
    public List<VoteResultDTO> myVotes(String username) {
        return voteRepository.findByOwnerUsernameOrderByIdDesc(username).stream()
            .map(this::toResult)
            .toList();
    }

    // Entity → DTO. 보기별 득표 수까지 집계해서 담는다.
    private VoteResultDTO toResult(VoteEntity vote) {
        List<VoteResultDTO.OptionResult> options = vote.getOptions().stream()
            .map(o -> new VoteResultDTO.OptionResult(
                o.getId(), o.getText(), ballotRepository.countByOptionId(o.getId())))
            .toList();
        return new VoteResultDTO(
            vote.getId(),
            vote.getShareCode(),
            vote.getQuestion(),
            vote.isClosed(),
            vote.getOwner() != null ? vote.getOwner().getUsername() : null,
            ballotRepository.countByVoteId(vote.getId()),
            options
        );
    }
}
