package com.teamnative.moss.domain.auth.dto;

import com.teamnative.moss.domain.auth.entity.Grade;
import com.teamnative.moss.domain.auth.entity.Role;

public record ProfileResponse(
        String name,
        String email,
        String number,
        Role role,
        Grade grade,
        long reviewCount,
        long reportCount,
        String schoolName,
        Double schoolLatitude,
        Double schoolLongitude,
        String profileImageUrl
) {
}
