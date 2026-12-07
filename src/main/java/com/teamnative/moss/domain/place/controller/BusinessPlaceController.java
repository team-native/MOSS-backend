package com.teamnative.moss.domain.place.controller;

import com.teamnative.moss.domain.place.dto.MyBusinessPlacesResponse;
import com.teamnative.moss.domain.place.service.BusinessPlaceAccessService;
import com.teamnative.moss.global.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/business/places")
@Tag(name = "Business Places")
public class BusinessPlaceController {
    private final BusinessPlaceAccessService businessPlaceAccessService;

    public BusinessPlaceController(BusinessPlaceAccessService businessPlaceAccessService) {
        this.businessPlaceAccessService = businessPlaceAccessService;
    }

    @GetMapping("/me")
    @Operation(summary = "내 매장 목록 조회", description = "사업자 인증이 승인된 로그인 업주의 매장 목록을 조회합니다.")
    public ApiResponse<MyBusinessPlacesResponse> getMyPlaces(
            @AuthenticationPrincipal String email) {
        return ApiResponse.success("내 매장 목록을 조회했습니다.",
                businessPlaceAccessService.getMyPlaces(email));
    }
}
