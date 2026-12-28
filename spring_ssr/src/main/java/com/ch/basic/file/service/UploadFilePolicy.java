package com.ch.basic.file.service;

import com.ch.basic.common.exception.BusinessRuleException;
import com.ch.basic.file.entity.FileEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 업로드를 허용할 파일 형식 정책 (허용 목록 방식)
 *
 * 왜 필요한가:
 *   업로드한 파일은 /uploads/** 로 우리 사이트와 "같은 주소"에서 열린다.
 *   .html, .svg 를 받아 주면 그 파일을 여는 순간 안의 스크립트가 우리 사이트 권한으로 실행된다(저장형 XSS).
 *
 * 왜 "금지 목록"이 아니라 "허용 목록"인가:
 *   .htm, .xhtml 처럼 빠뜨린 형식이 생기면 그대로 뚫리기 때문이다.
 *
 * ※ 화면의 accept 속성이나 Content-Type 은 클라이언트가 마음대로 바꿀 수 있어 검사 기준이 될 수 없다.
 */
public final class UploadFilePolicy {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private static final Set<String> DOCUMENT_EXTENSIONS = Set.of(
            "pdf", "txt", "csv", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "hwp", "hwpx", "zip");

    private UploadFilePolicy() {
    }

    /** 허용되지 않는 파일이 하나라도 있으면 400 — 디스크나 DB에 쓰기 전에 호출할 것 */
    public static void validate(List<MultipartFile> files, FileEntity.Usage usage) {
        if (files == null) return;
        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;  // 파일을 고르지 않은 input
            String extension = extensionOf(file.getOriginalFilename());
            boolean allowed = IMAGE_EXTENSIONS.contains(extension)
                    || (usage == FileEntity.Usage.ATTACHMENT && DOCUMENT_EXTENSIONS.contains(extension));
            if (!allowed) {
                throw new BusinessRuleException("올릴 수 없는 파일 형식입니다: " + file.getOriginalFilename());
            }
        }
    }

    /** 브라우저 화면에 바로 표시해도 되는 이미지인가 (/uploads 서빙용) */
    public static boolean isImage(String filename) {
        return IMAGE_EXTENSIONS.contains(extensionOf(filename));
    }

    private static String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
