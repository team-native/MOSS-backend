package com.teamnative.moss.domain.auth.service;

import com.teamnative.moss.domain.auth.entity.ProfilePhoto;
import com.teamnative.moss.domain.auth.repository.ProfilePhotoRepository;
import com.teamnative.moss.domain.auth.repository.UserRepository;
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
public class ProfilePhotoService {
    private static final long MAX_PHOTO_BYTES = 10L * 1024 * 1024;
    private static final String PROFILE_PHOTO_URL = "/auth/profile/photos/";

    private final UserRepository userRepository;
    private final ProfilePhotoRepository photoRepository;

    public ProfilePhotoService(UserRepository userRepository, ProfilePhotoRepository photoRepository) {
        this.userRepository = userRepository;
        this.photoRepository = photoRepository;
    }

    @Transactional
    public String upload(String email, MultipartFile file) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "계정을 찾을 수 없습니다."));
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진 파일을 선택해 주세요.");
        }
        if (file.getSize() > MAX_PHOTO_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진은 10MB 이하여야 합니다.");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        try {
            byte[] data = file.getBytes();
            String contentType = detectType(filename, data);
            ProfilePhoto photo = photoRepository.findByUser_Id(user.getId()).orElse(null);
            if (photo == null) {
                photo = new ProfilePhoto(user, contentType, data, LocalDateTime.now());
            } else {
                photo.replace(contentType, data, LocalDateTime.now());
            }
            photoRepository.save(photo);
            return PROFILE_PHOTO_URL + user.getId();
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진 파일을 읽을 수 없습니다.");
        }
    }

    @Transactional(readOnly = true)
    public PhotoData getPhoto(Long userId) {
        ProfilePhoto photo = photoRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "프로필 사진을 찾을 수 없습니다."));
        return new PhotoData(photo.getContentType(), photo.getImageData());
    }

    @Transactional(readOnly = true)
    public String getPhotoUrl(Long userId) {
        return photoRepository.existsByUser_Id(userId) ? PROFILE_PHOTO_URL + userId : null;
    }

    @Transactional
    public void delete(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "계정을 찾을 수 없습니다."));
        photoRepository.deleteByUser_Id(user.getId());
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
