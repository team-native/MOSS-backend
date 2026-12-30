package com.teamnative.moss.domain.auth.controller;

import com.teamnative.moss.domain.auth.dto.BusinessSignupRequest;
import com.teamnative.moss.domain.auth.dto.FindIdRequest;
import com.teamnative.moss.domain.auth.dto.FindIdResponse;
import com.teamnative.moss.domain.auth.dto.LoginRequest;
import com.teamnative.moss.domain.auth.dto.LoginResponse;
import com.teamnative.moss.domain.auth.dto.RefreshTokenRequest;
import com.teamnative.moss.domain.auth.dto.ResetPasswordRequest;
import com.teamnative.moss.domain.auth.dto.SignupResponse;
import com.teamnative.moss.domain.auth.dto.SendEmailRequest;
import com.teamnative.moss.domain.auth.dto.VerifyEmailRequest;
import com.teamnative.moss.domain.auth.dto.VerifyEmailResponse;
import com.teamnative.moss.domain.auth.dto.StudentSignupRequest;
import com.teamnative.moss.domain.auth.dto.ProfileResponse;
import com.teamnative.moss.domain.auth.dto.SchoolPreferenceRequest;
import com.teamnative.moss.domain.auth.dto.ProfileUpdateResponse;
import com.teamnative.moss.domain.auth.dto.UpdateProfileRequest;
import com.teamnative.moss.domain.auth.service.BusinessSignupService;
import com.teamnative.moss.domain.auth.service.FindIdService;
import com.teamnative.moss.domain.auth.service.EmailVerificationService;
import com.teamnative.moss.domain.auth.service.LoginService;
import com.teamnative.moss.domain.auth.service.LogoutService;
import com.teamnative.moss.domain.auth.service.StudentSignupService;
import com.teamnative.moss.domain.auth.service.AccountDeleteService;
import com.teamnative.moss.domain.auth.service.ProfileService;
import com.teamnative.moss.global.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.multipart.MultipartFile;
import com.teamnative.moss.domain.auth.service.ProfilePhotoService;
import com.teamnative.moss.domain.auth.service.ProfilePhotoService.PhotoData;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "인증 관련 API")
public class AuthController {
    private final StudentSignupService studentSignupService;
    private final BusinessSignupService businessSignupService;
    private final LoginService loginService;
    private final FindIdService findIdService;
    private final EmailVerificationService emailVerificationService;
    private final LogoutService logoutService;
    private final AccountDeleteService accountDeleteService;
    private final ProfileService profileService;
    private final ProfilePhotoService profilePhotoService;

    public AuthController(
            StudentSignupService studentSignupService,
            BusinessSignupService businessSignupService,
            LoginService loginService,
            FindIdService findIdService,
            EmailVerificationService emailVerificationService,
            LogoutService logoutService,
            AccountDeleteService accountDeleteService,
            ProfileService profileService,
            ProfilePhotoService profilePhotoService
    ) {
        this.studentSignupService = studentSignupService;
        this.businessSignupService = businessSignupService;
        this.loginService = loginService;
        this.findIdService = findIdService;
        this.emailVerificationService = emailVerificationService;
        this.logoutService = logoutService;
        this.accountDeleteService = accountDeleteService;
        this.profileService = profileService;
        this.profilePhotoService = profilePhotoService;
    }

    @PostMapping("/signup/business")
    @Operation(summary = "업주 회원가입", description = "업주 계정을 생성합니다.")
    public ResponseEntity<ApiResponse<SignupResponse>> signupBusiness(@Valid @RequestBody BusinessSignupRequest request) {
        SignupResponse response = businessSignupService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED, "회원가입이 완료되었습니다.", response));
    }

    @PostMapping("/signup/student")
    @Operation(summary = "학생 회원가입", description = "학생 계정을 생성합니다.")
    public ResponseEntity<ApiResponse<SignupResponse>> signupStudent(@Valid @RequestBody StudentSignupRequest request) {
        SignupResponse response = studentSignupService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED, "회원가입이 완료되었습니다.", response));
    }

    @PostMapping("/login")
    @Operation(summary = "로그인", description = "이메일과 비밀번호로 로그인하고 인증 토큰을 발급합니다.")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("로그인에 성공했습니다.", loginService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "토큰 갱신", description = "유효한 refresh token으로 인증 토큰을 갱신합니다.")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success("토큰이 갱신되었습니다.", loginService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "access token으로 현재 기기 세션을 종료합니다.")
    public ApiResponse<Void> logout(@RequestHeader("Authorization") String authorization) {
        String accessToken = authorization.substring("Bearer ".length());
        logoutService.logout(accessToken);
        return ApiResponse.success("로그아웃되었습니다.", null);
    }

    @PostMapping("/delete-account")
    @Operation(summary = "회원 탈퇴", description = "탈퇴 요청 후 30일의 유예 기간이 지나면 계정을 삭제합니다.")
    public ApiResponse<Void> deleteAccount(@org.springframework.security.core.annotation.AuthenticationPrincipal String email) {
        accountDeleteService.requestDeletion(email);
        return ApiResponse.success("탈퇴 요청이 접수되었습니다.", null);
    }

    @GetMapping("/profile")
    @Operation(summary = "프로필 조회", description = "인증된 회원의 이름, 이메일, 전화번호, 학년을 조회합니다.")
    public ApiResponse<ProfileResponse> profile(
            @org.springframework.security.core.annotation.AuthenticationPrincipal String email) {
        return ApiResponse.success("프로필을 조회했습니다.", profileService.getProfile(email));
    }

    @PutMapping(value = "/profile/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "프로필 사진 등록·변경", description = "인증된 회원의 프로필 사진을 JPG, PNG 또는 HEIC 파일로 저장합니다.")
    public ApiResponse<String> uploadProfilePhoto(@AuthenticationPrincipal String email,
                                                  @RequestParam("photo") MultipartFile photo) {
        return ApiResponse.success("프로필 사진을 저장했습니다.", profilePhotoService.upload(email, photo));
    }

    @DeleteMapping("/profile/photo")
    @Operation(summary = "프로필 사진 삭제", description = "인증된 회원의 프로필 사진을 삭제합니다.")
    public ApiResponse<Void> deleteProfilePhoto(@AuthenticationPrincipal String email) {
        profilePhotoService.delete(email);
        return ApiResponse.success("프로필 사진을 삭제했습니다.", null);
    }

    @GetMapping(value = "/profile/photos/{userId}")
    @Operation(summary = "프로필 사진 조회", description = "회원의 공개 프로필 사진 파일을 반환합니다.")
    public ResponseEntity<byte[]> getProfilePhoto(@PathVariable Long userId) {
        PhotoData photo = profilePhotoService.getPhoto(userId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.contentType()))
                .cacheControl(CacheControl.noCache()).header("X-Content-Type-Options", "nosniff").body(photo.data());
    }

    @PatchMapping("/profile")
    @Operation(summary = "회원 정보 수정", description = "인증된 사용자의 이름, 전화번호, 학년 또는 비밀번호를 수정합니다. 이메일은 변경할 수 없습니다.")
    public ApiResponse<ProfileUpdateResponse> updateProfile(
            @org.springframework.security.core.annotation.AuthenticationPrincipal String email,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.success("회원 정보가 수정되었습니다.", profileService.updateProfile(email, request));
    }

    @PutMapping("/profile/school")
    @Operation(summary = "내 학교 설정", description = "학생 프로필에 학교명과 위치를 저장합니다.")
    public ApiResponse<ProfileResponse> setSchool(
            @org.springframework.security.core.annotation.AuthenticationPrincipal String email,
            @Valid @RequestBody SchoolPreferenceRequest request) {
        return ApiResponse.success("학교를 설정했습니다.",
                profileService.setSchool(email, request.schoolName(), request.latitude(), request.longitude()));
    }

    @DeleteMapping("/profile/school")
    @Operation(summary = "내 학교 설정 해제", description = "저장한 학교 정보를 삭제합니다.")
    public ApiResponse<ProfileResponse> clearSchool(
            @org.springframework.security.core.annotation.AuthenticationPrincipal String email) {
        return ApiResponse.success("학교 설정을 해제했습니다.", profileService.clearSchool(email));
    }

    @PostMapping("/find-id")
    @Operation(summary = "아이디 찾기", description = "이름과 전화번호로 가입된 이메일과 계정 생성일을 조회합니다.")
    public ApiResponse<FindIdResponse> findId(@Valid @RequestBody FindIdRequest request) {
        return ApiResponse.success("계정 정보를 찾았습니다.", findIdService.findId(request));
    }

    @PostMapping("/send-email")
    @Operation(summary = "이메일 인증번호 발송", description = "입력한 이메일 주소로 2분간 유효한 인증번호를 발송합니다.")
    public ApiResponse<Void> sendEmail(@Valid @RequestBody SendEmailRequest request) {
        emailVerificationService.sendVerificationCode(request);
        return ApiResponse.success("인증번호를 이메일로 발송했습니다.", null);
    }

    @PostMapping("/verify-email")
    @Operation(summary = "이메일 인증번호 확인", description = "유효한 인증번호를 확인하고 비밀번호 재설정 토큰을 발급합니다.")
    public ApiResponse<VerifyEmailResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return ApiResponse.success("이메일 인증에 성공했습니다.", emailVerificationService.verifyEmail(request));
    }

    @PatchMapping("/reset-password")
    @Operation(summary = "비밀번호 재설정", description = "이메일 인증으로 발급된 토큰을 사용해 비밀번호를 재설정합니다.")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        emailVerificationService.resetPassword(request);
        return ApiResponse.success("비밀번호가 변경되었습니다.", null);
    }
}
