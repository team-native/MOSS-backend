package com.teamnative.moss.domain.review.dto;

public record ReviewPhotoResponse(String id, String url) {
    public static ReviewPhotoResponse from(Long id) {
        return new ReviewPhotoResponse(id.toString(), "/review/photos/" + id);
    }
}
