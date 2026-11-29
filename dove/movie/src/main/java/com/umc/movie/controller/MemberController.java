package com.umc.movie.controller;

import com.umc.movie.config.AuthErrorResponse;
import com.umc.movie.config.SwaggerConfig;
import com.umc.movie.config.SwaggerExamples;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.umc.movie.dto.*;
import com.umc.movie.interceptor.AuthInterceptor;
import com.umc.movie.service.MemberService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // 반환값이 JSON임
@RequiredArgsConstructor
@RequestMapping("/members")
@Tag(name = "회원", description = "회원가입과 내 정보 API")
public class MemberController {

    private final MemberService memberService;

    @Operation(
            summary = "닉네임 사용 가능 여부 확인",
            description = "공개 API입니다. 사용할 수 있는 닉네임이면 available이 true입니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "COMMON400 닉네임 길이(2~12자) 위반",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "COMMON400", value = SwaggerExamples.PARAMETER_INVALID)
                    }))
    })
    @GetMapping("/nickname/{nickname}")
    public NicknameCheckResponse checkNickname(@PathVariable @Size(min = 2, max = 12) String nickname) { // URL에서 값 꺼내 매개변수로 넣어줌
        return memberService.checkNickname(nickname);
    }

    @Operation(
            summary = "이메일 사용 가능 여부 확인",
            description = "공개 API입니다. 사용할 수 있는 이메일이면 available이 true입니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "COMMON400 이메일 형식 위반",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "COMMON400", value = SwaggerExamples.PARAMETER_INVALID)
                    }))
    })
    @GetMapping("/email/{email}")
    public EmailCheckResponse checkEmail(@PathVariable @Email(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") String email) {
        return memberService.checkEmail(email);
    }

    @Operation(
            summary = "회원가입",
            description = "이메일, 비밀번호, 닉네임으로 회원을 등록합니다. 토큰이 없어도 호출할 수 있는 공개 API입니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "회원가입 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "COMMON400_1 입력값 검증 실패",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "COMMON400_1", value = """
                                    { "isSuccess": false, "code": "COMMON400_1", "message": "올바른 이메일 형식이 아닙니다.", "result": null }
                                    """)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "MEMBER409_1, MEMBER409_2 이메일 또는 닉네임 중복",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "MEMBER409_1", value = SwaggerExamples.EMAIL_DUPLICATED),
                            @ExampleObject(name = "MEMBER409_2", value = SwaggerExamples.NICKNAME_DUPLICATED)
                    }))
    })
    @PostMapping
    public ResponseEntity<ApiResponse<MemberResponse>> signUp(
            @Valid @RequestBody SignUpRequest request
    ) {
        MemberResponse response = memberService.signUp(request);
        return ResponseEntity.status(201)
                .body(ApiResponse.created("회원가입에 성공했습니다.", response));
    }

    @Operation(
            summary = "내 정보 조회",
            description = "토큰의 주인인 회원의 정보를 조회합니다."
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @AuthErrorResponse
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "MEMBER404_1 회원 없음",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "MEMBER404_1", value = SwaggerExamples.MEMBER_NOT_FOUND)
                    }))
    })
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MemberInfoResponse>> getMyInfo(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId) {
        MemberInfoResponse response = memberService.getMyInfo(memberId);

        return ResponseEntity.ok(ApiResponse.ok("회원 정보를 조회했습니다.", response));
    }

    @Operation(
            summary = "내 정보 수정",
            description = "토큰의 주인인 회원의 닉네임을 수정합니다."
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @AuthErrorResponse
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "COMMON400_1 입력값 검증 실패",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "COMMON400_1", value = """
                                    { "isSuccess": false, "code": "COMMON400_1", "message": "닉네임은 2자 이상 12자 이하여야 합니다.", "result": null }
                                    """)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "MEMBER404_1 회원 없음",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "MEMBER404_1", value = SwaggerExamples.MEMBER_NOT_FOUND)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "MEMBER409_2 닉네임 중복",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "MEMBER409_2", value = SwaggerExamples.NICKNAME_DUPLICATED)
                    }))
    })
    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<MemberInfoResponse>> updateInfo(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
            @Valid @RequestBody MemberUpdateRequest request) {
        MemberInfoResponse response = memberService.updateInfo(memberId, request);

        return ResponseEntity.ok(ApiResponse.ok("회원 정보를 수정했습니다.", response));
    }
}
