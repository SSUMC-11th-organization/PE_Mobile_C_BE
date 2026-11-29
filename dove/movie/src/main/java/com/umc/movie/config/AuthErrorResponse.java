package com.umc.movie.config;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 토큰이 필요한 API가 공통으로 돌려주는 401 응답 설명입니다. */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(
        responseCode = "401", description = "AUTH401_2 토큰 없음 / AUTH401_3 유효하지 않은 토큰 / AUTH401_4 만료된 토큰",
        content = @Content(mediaType = "application/json", examples = {
                @ExampleObject(name = "AUTH401_2", value = SwaggerExamples.TOKEN_MISSING),
                @ExampleObject(name = "AUTH401_3", value = SwaggerExamples.TOKEN_INVALID),
                @ExampleObject(name = "AUTH401_4", value = SwaggerExamples.TOKEN_EXPIRED)
        }))
public @interface AuthErrorResponse {
}
