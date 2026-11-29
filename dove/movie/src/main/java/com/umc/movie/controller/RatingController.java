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
import com.umc.movie.service.RatingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "평점", description = "영화 평점 등록/수정/삭제와 유저별 조회 API")
public class RatingController {

    private final RatingService ratingService;

    @Operation(
            summary = "유저별 평점 조회",
            description = "누구나 호출할 수 있는 공개 API입니다. 최신순으로 페이지 단위 조회합니다. page는 0부터, size는 1~100입니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "COMMON400 page 또는 size 범위 위반",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "COMMON400", value = SwaggerExamples.PARAMETER_INVALID)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "MEMBER404_1 회원 없음",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "MEMBER404_1", value = SwaggerExamples.MEMBER_NOT_FOUND)
                    }))
    })
    @GetMapping("/members/{memberId}/ratings")
    public RatingPageResponse getRatingsByMember(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ratingService.getRatingsByMember(memberId, page, size);
    }

    @Operation(
            summary = "평점 등록",
            description = "토큰의 주인인 회원이 영화 하나에 별점(1~5)과 후기를 남깁니다. 영화마다 한 번만 등록할 수 있습니다."
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @AuthErrorResponse
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "평점 등록 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "COMMON400_1 입력값 검증 실패",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "COMMON400_1", value = """
                                    { "isSuccess": false, "code": "COMMON400_1", "message": "별점은 5점 이하여야 합니다.", "result": null }
                                    """)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "MEMBER404_1 회원 없음",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "MEMBER404_1", value = SwaggerExamples.MEMBER_NOT_FOUND)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409", description = "RATING409_1 이미 평점을 남긴 영화",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "RATING409_1", value = SwaggerExamples.RATING_DUPLICATED)
                    }))
    })
    @PostMapping("/ratings")
    public ResponseEntity<ApiResponse<RatingResponse>> create(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
            @Valid @RequestBody CreateRatingRequest request) {
        RatingResponse response = ratingService.create(memberId, request);
        return ResponseEntity.status(201).body(ApiResponse.created("평점 등록에 성공했습니다.", response));
    }

    @Operation(
            summary = "평점 수정",
            description = "본인이 작성한 평점의 별점과 후기를 수정합니다."
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @AuthErrorResponse
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "COMMON400_1 입력값 검증 실패",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "COMMON400_1", value = """
                                    { "isSuccess": false, "code": "COMMON400_1", "message": "별점을 입력해주세요.", "result": null }
                                    """)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403", description = "RATING403_1 남의 평점",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "RATING403_1", value = SwaggerExamples.RATING_FORBIDDEN)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "RATING404_1 평점 없음",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "RATING404_1", value = SwaggerExamples.RATING_NOT_FOUND)
                    }))
    })
    @PatchMapping("/ratings/{ratingId}")
    public ResponseEntity<ApiResponse<RatingResponse>> update(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
            @PathVariable Long ratingId,
            @Valid @RequestBody UpdateRatingRequest request) {
        RatingResponse response = ratingService.update(ratingId, memberId, request);
        return ResponseEntity.ok(ApiResponse.ok("평점 수정에 성공했습니다.", response));
    }

    @Operation(
            summary = "평점 삭제",
            description = "본인이 작성한 평점을 삭제합니다."
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @AuthErrorResponse
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "삭제 성공", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403", description = "RATING403_1 남의 평점",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "RATING403_1", value = SwaggerExamples.RATING_FORBIDDEN)
                    })),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "RATING404_1 평점 없음",
                    content = @Content(mediaType = "application/json", examples = {
                            @ExampleObject(name = "RATING404_1", value = SwaggerExamples.RATING_NOT_FOUND)
                    }))
    })
    @DeleteMapping("/ratings/{ratingId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
            @PathVariable Long ratingId) {
        ratingService.delete(ratingId, memberId);
        return ResponseEntity.ok(ApiResponse.ok("평점을 삭제했습니다.", null)); // 요청 성공, 돌려줄 내용은 없음
    }
}
