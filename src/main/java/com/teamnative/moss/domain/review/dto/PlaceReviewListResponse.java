package com.teamnative.moss.domain.review.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.teamnative.moss.domain.review.entity.ReviewFacilityTag;

public record PlaceReviewListResponse(
        String placeId,
        long reviewCount,
        BigDecimal averageRating,
        NoiseDistribution noiseDistribution,
        List<Review> reviews,
        int page,
        int pageSize,
        boolean hasNext
) {
    public PlaceReviewListResponse {
        reviews = List.copyOf(reviews);
    }

    public record NoiseDistribution(long quiet, long normal, long talk) {}

    public record Review(
            String id,
            String authorNickname,
            String authorProfileImageUrl,
            BigDecimal rating,
            String noiseLevel,
            String content,
            List<String> photoUrls,
            List<ReviewFacilityTag> facilities,
            LocalDateTime createdAt,
            BusinessReply businessReply
    ) {
        public Review {
            photoUrls = List.copyOf(photoUrls);
            facilities = List.copyOf(facilities);
        }
    }

    public record BusinessReply(String content, LocalDateTime createdAt,
                                LocalDateTime updatedAt) {}
}
