package com.teamnative.moss.domain.review.controller;

import com.teamnative.moss.domain.review.dto.ReviewPhotoResponse;
import com.teamnative.moss.domain.review.service.ReviewPhotoService;
import com.teamnative.moss.domain.review.service.ReviewPhotoService.PhotoData;
import com.teamnative.moss.global.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/review/photos")
@Tag(name = "Review Photos")
public class ReviewPhotoController {
    private final ReviewPhotoService photoService;

    public ReviewPhotoController(ReviewPhotoService photoService) { this.photoService = photoService; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "리뷰 사진 업로드", description = "로그인한 학생이 JPG, PNG, HEIC 리뷰 사진을 업로드합니다.")
    public ApiResponse<ReviewPhotoResponse> upload(@AuthenticationPrincipal String email,
                                                   @RequestParam("photo") MultipartFile photo) {
        return ApiResponse.success(HttpStatus.CREATED, "리뷰 사진을 등록했습니다.", photoService.upload(email, photo));
    }

    @GetMapping("/{photoId}")
    @Operation(summary = "리뷰 사진 파일 조회", description = "업로드된 리뷰 사진 파일을 반환합니다.")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long photoId) {
        PhotoData photo = photoService.getPhoto(photoId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.contentType()))
                .cacheControl(CacheControl.noCache()).header("X-Content-Type-Options", "nosniff").body(photo.data());
    }
}
