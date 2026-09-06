package com.daily.photo.photo;

import com.daily.photo.common.dto.PageResponse;
import com.daily.photo.jwt.model.CustomUserAccount;
import com.daily.photo.photo.dto.LikeResultDTO;
import com.daily.photo.photo.dto.PhotoDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;

    // 피드 목록 — 최신순, 페이지당 10개. 프론트는 page만 올려가며 계속 요청한다 (무한 스크롤).
    @GetMapping
    public ResponseEntity<PageResponse<PhotoDTO>> getFeed(
        @RequestParam(defaultValue = "0") int page,
        @AuthenticationPrincipal CustomUserAccount me) {
        // page가 음수면 0으로 보정 — PageRequest.of는 음수를 받으면 예외(500)를 던진다
        return ResponseEntity.ok(photoService.getFeed(Math.max(page, 0), me.getId()));
    }

    // 사진 업로드 — multipart/form-data (image 파일 + caption 텍스트)
    // 오늘 이미 올렸으면 서비스가 400 + "내일 다시 올릴 수 있어요"를 던진다.
    @PostMapping
    public ResponseEntity<PhotoDTO> upload(
        @RequestParam(value = "image", required = false) MultipartFile image,
        @RequestParam(value = "caption", required = false) String caption,
        @AuthenticationPrincipal CustomUserAccount me) {
        return ResponseEntity.ok(photoService.upload(me.getId(), image, caption));
    }

    // 좋아요 토글 — 누르면 등록, 다시 누르면 취소. 응답의 서버 확정값으로 프론트가 다시 그린다.
    @PostMapping("/{photoId}/like")
    public ResponseEntity<LikeResultDTO> toggleLike(
        @PathVariable Long photoId,
        @AuthenticationPrincipal CustomUserAccount me) {
        return ResponseEntity.ok(photoService.toggleLike(me.getId(), photoId));
    }
}
