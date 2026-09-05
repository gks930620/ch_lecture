package com.daily.photo.photo;

import com.daily.photo.jwt.model.CustomUserAccount;
import com.daily.photo.photo.dto.PhotoDTO;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//내 프로필 관련 API
@RestController
@RequestMapping("/api/my")
@RequiredArgsConstructor
public class MyController {

    private final PhotoService photoService;

    // 내 정보 — 프론트가 "누구로 로그인했는지" 표시할 때 사용
    @GetMapping("/info")
    public ResponseEntity<?> myInfo(@AuthenticationPrincipal CustomUserAccount me) {
        return ResponseEntity.ok(Map.of("username", me.getUsername()));
    }

    // 내가 올린 사진 모아보기 (최신순)
    @GetMapping("/photos")
    public ResponseEntity<List<PhotoDTO>> myPhotos(@AuthenticationPrincipal CustomUserAccount me) {
        return ResponseEntity.ok(photoService.getMyPhotos(me.getId()));
    }
}
