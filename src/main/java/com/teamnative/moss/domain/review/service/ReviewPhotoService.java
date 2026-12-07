package com.teamnative.moss.domain.review.service;

import com.teamnative.moss.domain.auth.entity.Role;
import com.teamnative.moss.domain.auth.entity.UserAccount;
import com.teamnative.moss.domain.auth.repository.UserRepository;
import com.teamnative.moss.domain.review.dto.ReviewPhotoResponse;
import com.teamnative.moss.domain.review.entity.ReviewPhoto;
import com.teamnative.moss.domain.review.repository.ReviewPhotoRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewPhotoService {
    private static final long MAX_PHOTO_BYTES = 10L * 1024 * 1024;
    private final UserRepository userRepository;
    private final ReviewPhotoRepository photoRepository;

    public ReviewPhotoService(UserRepository userRepository, ReviewPhotoRepository photoRepository) {
        this.userRepository = userRepository;
        this.photoRepository = photoRepository;
    }

    @Transactional
    public ReviewPhotoResponse upload(String email, MultipartFile file) {
        UserAccount uploader = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."));
        if (uploader.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "학생 회원만 리뷰 사진을 업로드할 수 있습니다.");
        }
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진 파일을 선택해 주세요.");
        if (file.getSize() > MAX_PHOTO_BYTES) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진은 장당 10MB 이하여야 합니다.");
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        try {
            byte[] data = file.getBytes();
            String contentType = detectType(filename, data);
            ReviewPhoto saved = photoRepository.save(new ReviewPhoto(uploader, contentType, data, LocalDateTime.now()));
            return ReviewPhotoResponse.from(saved.getId());
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진 파일을 읽을 수 없습니다.");
        }
    }

    @Transactional(readOnly = true)
    public PhotoData getPhoto(Long photoId) {
        ReviewPhoto photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "리뷰 사진을 찾을 수 없습니다."));
        return new PhotoData(photo.getContentType(), photo.getImageData());
    }

    private String detectType(String filename, byte[] data) {
        if ((filename.endsWith(".jpg") || filename.endsWith(".jpeg")) && data.length >= 3
                && (data[0] & 255) == 255 && (data[1] & 255) == 216 && (data[2] & 255) == 255) return "image/jpeg";
        if (filename.endsWith(".png") && startsWith(data, new byte[]{(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10})) return "image/png";
        if (filename.endsWith(".heic") && data.length >= 12 && data[4] == 'f' && data[5] == 't'
                && data[6] == 'y' && data[7] == 'p') {
            String brand = new String(data, 8, 4, StandardCharsets.US_ASCII);
            if (brand.equals("heic") || brand.equals("heix") || brand.equals("hevc") || brand.equals("hevx")) return "image/heic";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진은 JPG, PNG, HEIC 형식이어야 합니다.");
    }

    private boolean startsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) if (data[i] != prefix[i]) return false;
        return true;
    }

    public record PhotoData(String contentType, byte[] data) {}
}
