package com.daily.photo.common.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * 업로드 파일을 로컬 uploads/ 폴더에 저장한다. (spring_csr_final 강의의 LocalFileStorage 를 단순화)
 * - 저장 파일명은 UUID 로 새로 만든다: 원본 파일명을 그대로 쓰면
 *   ① 같은 이름의 파일이 서로 덮어쓰고 ② 한글/특수문자 파일명이 URL에서 문제를 일으키기 때문.
 * - 반환값은 웹 경로(/uploads/xxx.jpg) — DB에는 이 경로를 저장하고, 프론트 <img src>에 그대로 쓴다.
 */
@Component
@Slf4j
public class FileStore {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public String saveImage(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = extractExtension(originalFilename);
        String storedFilename = UUID.randomUUID() + extension;

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);  // uploads 폴더가 없으면 생성
            Files.write(uploadPath.resolve(storedFilename), file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("파일 저장 실패: " + originalFilename, e);
        }

        log.info("파일 저장 완료 - 원본: {}, 저장: {}", originalFilename, storedFilename);
        return "/uploads/" + storedFilename;
    }

    private String extractExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf("."));
        }
        return "";
    }
}
