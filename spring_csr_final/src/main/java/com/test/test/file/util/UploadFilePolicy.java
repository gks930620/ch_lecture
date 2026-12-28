package com.test.test.file.util;

import com.test.test.common.exception.BusinessRuleException;
import com.test.test.file.entity.FileEntity;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.web.multipart.MultipartFile;

/**
 * 업로드를 허용할 파일 형식 정책 (허용 목록 방식)
 *
 * 왜 필요한가:
 *   업로드한 파일은 /uploads/** 로 우리 사이트와 "같은 주소"에서 열린다.
 *   .html, .svg 를 받아 주면 그 파일을 여는 순간 안의 스크립트가 우리 사이트 권한으로 실행된다(저장형 XSS).
 *
 * 왜 "금지 목록"이 아니라 "허용 목록"인가:
 *   .htm, .xhtml, .svgz 처럼 빠뜨린 형식이 생기면 그대로 뚫리기 때문이다.
 *
 * Content-Type(file.getContentType())은 클라이언트가 마음대로 정할 수 있는 값이라 검사 기준으로 쓰지 않는다.
 */
public final class UploadFilePolicy {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private static final Set<String> DOCUMENT_EXTENSIONS = Set.of(
            "pdf", "txt", "csv", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "hwp", "hwpx", "zip");

    private UploadFilePolicy() {
    }

    /** 허용되지 않는 파일이 하나라도 있으면 400 (하나도 저장하기 전에 호출할 것) */
    public static void validate(List<MultipartFile> files, FileEntity.Usage usage) {
        files.stream()
                .filter(file -> !file.isEmpty())
                .forEach(file -> validate(file.getOriginalFilename(), usage));
    }

    private static void validate(String filename, FileEntity.Usage usage) {
        String extension = extractExtension(filename);
        boolean allowed = IMAGE_EXTENSIONS.contains(extension)
                || (usage == FileEntity.Usage.ATTACHMENT && DOCUMENT_EXTENSIONS.contains(extension));
        if (!allowed) {
            throw new BusinessRuleException("File type not allowed: " + filename);
        }
    }

    private static String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
