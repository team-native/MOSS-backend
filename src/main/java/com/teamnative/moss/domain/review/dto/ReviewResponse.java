package com.teamnative.moss.domain.review.dto;

import com.teamnative.moss.domain.review.entity.PlaceReview;
import com.teamnative.moss.domain.review.entity.ReviewFacilityTag;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReviewResponse(
        String id,
        String placeId,
        String placeName,
        String authorNickname,
        String authorProfileImageUrl,
        BigDecimal rating,
        String noiseLevel,
        String content,
        List<String> photoUrls,
        List<ReviewFacilityTag> facilities,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime deletedAt,
        LocalDateTime restoreUntil
) {
    public ReviewResponse {
        photoUrls = List.copyOf(photoUrls);
        facilities = List.copyOf(facilities);
    }

    public static ReviewResponse from(PlaceReview review, String authorProfileImageUrl) {
        return new ReviewResponse(review.getId().toString(), review.getPlace().getId().toString(),
                review.getPlace().getName(), review.getAuthor().getNickname(), authorProfileImageUrl,
                review.getRating(), review.getNoiseLevel().name(), review.getContent(),
                review.getPhotoUrls(), review.getFacilities(), review.getCreatedAt(), review.getUpdatedAt(), review.getDeletedAt(),
                review.getRestoreUntil());
    }
}
