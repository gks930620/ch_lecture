package com.moyeora.study;

import com.moyeora.study.dto.*;
import com.moyeora.user.UserEntity;
import com.moyeora.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 스터디 모집 서비스 — 비즈니스 규칙은 전부 여기서 검증한다
 *
 * 화면(버튼 비활성화)은 "안내"일 뿐이고, 규칙을 실제로 지키는 곳은 서버다.
 * 버튼을 숨겨도 URL로 직접 요청하면 뚫리기 때문에, 아래 규칙을 모두 서버에서 다시 확인한다:
 *   - 모임장은 자기 스터디에 신청 불가
 *   - 마감일이 지나면 신청 불가
 *   - 정원이 차면 신청 불가 (+ 승인 시점에도 재확인)
 *   - 수정/삭제/신청자 관리/승인/거절은 모임장만
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudyService {

    private final StudyRepository studyRepository;
    private final StudyApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    // ─────────────────── 모집글 CRUD ───────────────────

    /** 모집글 작성 */
    @Transactional
    public Long create(StudyForm form, Long ownerId) {
        UserEntity owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        StudyEntity study = StudyEntity.builder()
                .owner(owner)
                .title(form.getTitle())
                .description(form.getDescription())
                .capacity(form.getCapacity())
                .deadline(form.getDeadline())
                .createdAt(LocalDateTime.now())
                .build();
        return studyRepository.save(study).getId();
    }

    /** 모집글 수정 — 모임장만 */
    @Transactional
    public void update(Long studyId, StudyForm form, Long userId) {
        StudyEntity study = getStudyOrThrow(studyId);
        validateOwner(study, userId);

        // 이미 승인된 인원보다 정원을 작게 줄이는 것은 막는다
        long memberCount = countApproved(studyId) + 1;   // 모임장 포함
        if (form.getCapacity() < memberCount) {
            throw new IllegalStateException("현재 인원(" + memberCount + "명)보다 정원을 작게 수정할 수 없습니다.");
        }
        study.update(form.getTitle(), form.getDescription(), form.getCapacity(), form.getDeadline());
        // ※ 트랜잭션 안에서 엔티티를 바꾸면 JPA 변경감지(dirty checking)가 UPDATE를 실행 — save() 호출 불필요
    }

    /** 모집글 삭제 — 모임장만 (딸린 신청들도 함께 삭제) */
    @Transactional
    public void delete(Long studyId, Long userId) {
        StudyEntity study = getStudyOrThrow(studyId);
        validateOwner(study, userId);

        applicationRepository.deleteAll(applicationRepository.findAllByStudyIdOrderByIdAsc(studyId));
        studyRepository.delete(study);
    }

    /** 수정 폼에 채워 넣을 기존 값 — 모임장만 조회 가능 */
    public StudyForm getFormForEdit(Long studyId, Long userId) {
        StudyEntity study = getStudyOrThrow(studyId);
        validateOwner(study, userId);

        StudyForm form = new StudyForm();
        form.setTitle(study.getTitle());
        form.setDescription(study.getDescription());
        form.setCapacity(study.getCapacity());
        form.setDeadline(study.getDeadline());
        return form;
    }

    // ─────────────────── 조회 ───────────────────

    /** 모집글 목록 (마감 임박/모집마감 표시 정보 포함) */
    public List<StudyListResponse> getStudies() {
        LocalDate today = LocalDate.now();
        return studyRepository.findAllByOrderByIdDesc().stream()
                .map(study -> StudyListResponse.from(study, countApproved(study.getId()), today))
                .toList();
    }

    /**
     * 모집글 상세
     *
     * @param loginUserId 비로그인이면 null — 보는 사람 기준 정보(내 신청 상태 등)를 함께 계산
     */
    public StudyDetailResponse getStudy(Long studyId, Long loginUserId) {
        StudyEntity study = getStudyOrThrow(studyId);

        // 참여자 목록 = 모임장 + 승인된 신청자
        List<String> participants = new ArrayList<>();
        participants.add(study.getOwner().getNickname() + " (모임장)");
        List<StudyApplicationEntity> applications = applicationRepository.findAllByStudyIdOrderByIdAsc(studyId);
        applications.stream()
                .filter(app -> app.getStatus() == ApplicationStatus.APPROVED)
                .forEach(app -> participants.add(app.getApplicant().getNickname()));

        boolean owner = loginUserId != null && study.getOwner().getId().equals(loginUserId);
        ApplicationStatus myStatus = (loginUserId == null) ? null : applications.stream()
                .filter(app -> app.getApplicant().getId().equals(loginUserId))
                .map(StudyApplicationEntity::getStatus)
                .findFirst().orElse(null);

        return StudyDetailResponse.from(study, countApproved(studyId), LocalDate.now(),
                participants, owner, myStatus);
    }

    /** 내가 모임장인 스터디 목록 */
    public List<StudyListResponse> getMyOwnedStudies(Long userId) {
        LocalDate today = LocalDate.now();
        return studyRepository.findAllByOwnerIdOrderByIdDesc(userId).stream()
                .map(study -> StudyListResponse.from(study, countApproved(study.getId()), today))
                .toList();
    }

    /** 내가 신청한 스터디 목록 (대기중/승인됨/거절됨 상태 포함) */
    public List<AppliedStudyResponse> getMyAppliedStudies(Long userId) {
        return applicationRepository.findAllByApplicantIdOrderByIdDesc(userId).stream()
                .map(AppliedStudyResponse::from)
                .toList();
    }

    // ─────────────────── 신청 → 승인/거절 ───────────────────

    /** 스터디 신청 — 성공하면 "대기중" 상태로 저장된다 */
    @Transactional
    public void apply(Long studyId, Long userId) {
        StudyEntity study = getStudyOrThrow(studyId);
        UserEntity applicant = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        // 규칙 1: 모임장은 자기 스터디에 신청 불가
        if (study.getOwner().getId().equals(userId)) {
            throw new IllegalStateException("모임장은 자기 스터디에 신청할 수 없습니다.");
        }
        // 규칙 2: 마감일이 지나면 신청 불가
        if (study.isClosed(LocalDate.now())) {
            throw new IllegalStateException("모집이 마감된 스터디입니다.");
        }
        // 규칙 3: 정원이 차면 신청 불가 (버튼 비활성화와 별개로 서버에서도 거부)
        if (countApproved(studyId) + 1 >= study.getCapacity()) {
            throw new IllegalStateException("정원이 가득 찬 스터디입니다.");
        }
        // 규칙 4: 중복 신청 불가 (거절된 사람의 재신청도 막는다 — 단순하게)
        if (applicationRepository.findByStudyIdAndApplicantId(studyId, userId).isPresent()) {
            throw new IllegalStateException("이미 신청한 스터디입니다.");
        }

        StudyApplicationEntity application = StudyApplicationEntity.builder()
                .study(study)
                .applicant(applicant)
                .status(ApplicationStatus.WAITING)
                .appliedAt(LocalDateTime.now())
                .build();
        applicationRepository.save(application);
    }

    /** 신청자 목록 — 모임장 전용 */
    public List<ApplicantResponse> getApplicants(Long studyId, Long userId) {
        StudyEntity study = getStudyOrThrow(studyId);
        validateOwner(study, userId);

        return applicationRepository.findAllByStudyIdOrderByIdAsc(studyId).stream()
                .map(ApplicantResponse::from)
                .toList();
    }

    /**
     * 신청 승인 — 모임장 전용
     *
     * ★ 정원 재확인(동시성 이슈):
     *   신청자 관리 화면을 열어둔 사이에 다른 신청이 승인되어 정원이 찼을 수 있으므로,
     *   승인 "시점"에 승인 인원을 다시 조회해서 확인한다.
     *   다만 이 재조회 검증도 두 요청이 완전히 동시에 들어오면(재조회와 저장 사이에 끼어들면)
     *   정원을 넘길 수 있다. 완벽히 막으려면 DB 락(비관적 락)이나 제약조건이 필요한데,
     *   이 프로젝트 수준에서는 "승인 직전 재확인"까지만 한다. (스펙의 "동시성 문제 첫 체감" 지점)
     */
    @Transactional
    public void approve(Long applicationId, Long userId) {
        StudyApplicationEntity application = getApplicationOrThrow(applicationId);
        StudyEntity study = application.getStudy();
        validateOwner(study, userId);

        if (application.getStatus() != ApplicationStatus.WAITING) {
            throw new IllegalStateException("대기중인 신청만 승인할 수 있습니다.");
        }
        // 정원 재확인 (모임장 포함 인원이 정원에 도달했으면 승인 불가)
        if (countApproved(study.getId()) + 1 >= study.getCapacity()) {
            throw new IllegalStateException("정원이 가득 차서 더 이상 승인할 수 없습니다.");
        }
        application.approve();   // 변경감지로 UPDATE
    }

    /** 신청 거절 — 모임장 전용 */
    @Transactional
    public void reject(Long applicationId, Long userId) {
        StudyApplicationEntity application = getApplicationOrThrow(applicationId);
        validateOwner(application.getStudy(), userId);

        if (application.getStatus() != ApplicationStatus.WAITING) {
            throw new IllegalStateException("대기중인 신청만 거절할 수 있습니다.");
        }
        application.reject();
    }

    /** 승인/거절 후 돌아갈 스터디 ID */
    public Long getStudyIdOfApplication(Long applicationId) {
        return getApplicationOrThrow(applicationId).getStudy().getId();
    }

    // ─────────────────── 채팅방 입장 검증 ───────────────────

    /**
     * 채팅방 입장 자격: 모임장 또는 "승인된" 참여자
     * 페이지 진입(Controller)과 STOMP 메시지 처리 양쪽에서 이 메서드로 검증한다.
     */
    public boolean isChatMember(Long studyId, String username) {
        return studyRepository.existsByIdAndOwnerUsername(studyId, username)
                || applicationRepository.existsByStudyIdAndApplicantUsernameAndStatus(
                        studyId, username, ApplicationStatus.APPROVED);
    }

    // ─────────────────── 공통 내부 메서드 ───────────────────

    private StudyEntity getStudyOrThrow(Long studyId) {
        return studyRepository.findById(studyId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모집글입니다. id=" + studyId));
    }

    private StudyApplicationEntity getApplicationOrThrow(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 신청입니다. id=" + applicationId));
    }

    /** 모임장 권한 확인 — 아니면 예외 */
    private void validateOwner(StudyEntity study, Long userId) {
        if (!study.getOwner().getId().equals(userId)) {
            throw new IllegalStateException("모임장만 할 수 있는 작업입니다.");
        }
    }

    /** 승인된 신청자 수 */
    private long countApproved(Long studyId) {
        return applicationRepository.countByStudyIdAndStatus(studyId, ApplicationStatus.APPROVED);
    }
}
