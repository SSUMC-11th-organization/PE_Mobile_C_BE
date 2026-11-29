package com.umc.movie.config;

/**
 * Swagger 문서에 보여줄 실패 응답 예시 모음입니다.
 * 애노테이션에는 컴파일 시점 상수만 넣을 수 있어서 ErrorCode 대신 문자열로 적어둡니다.
 * ErrorCode의 code나 message를 바꾸면 여기도 함께 바꿔주세요.
 */
public final class SwaggerExamples {

    public static final String VALIDATION_FAILED = """
            { "isSuccess": false, "code": "COMMON400_1", "message": "영화 ID를 입력해주세요.", "result": null }
            """;

    public static final String PARAMETER_INVALID = """
            { "isSuccess": false, "code": "COMMON400", "message": "Validation failure", "result": null }
            """;

    public static final String LOGIN_FAILED = """
            { "isSuccess": false, "code": "AUTH401_1", "message": "이메일 또는 비밀번호가 올바르지 않습니다.", "result": null }
            """;

    public static final String TOKEN_MISSING = """
            { "isSuccess": false, "code": "AUTH401_2", "message": "로그인이 필요한 요청입니다.", "result": null }
            """;

    public static final String TOKEN_INVALID = """
            { "isSuccess": false, "code": "AUTH401_3", "message": "유효하지 않은 토큰입니다.", "result": null }
            """;

    public static final String TOKEN_EXPIRED = """
            { "isSuccess": false, "code": "AUTH401_4", "message": "토큰이 만료되었습니다. 다시 로그인해주세요.", "result": null }
            """;

    public static final String RATING_FORBIDDEN = """
            { "isSuccess": false, "code": "RATING403_1", "message": "본인이 작성한 평점만 수정하거나 삭제할 수 있습니다.", "result": null }
            """;

    public static final String MEMBER_NOT_FOUND = """
            { "isSuccess": false, "code": "MEMBER404_1", "message": "존재하지 않는 유저입니다.", "result": null }
            """;

    public static final String RATING_NOT_FOUND = """
            { "isSuccess": false, "code": "RATING404_1", "message": "존재하지 않는 평점입니다.", "result": null }
            """;

    public static final String FAVORITE_NOT_FOUND = """
            { "isSuccess": false, "code": "FAVORITE404_1", "message": "즐겨찾기한 영화를 찾을 수 없습니다.", "result": null }
            """;

    public static final String EMAIL_DUPLICATED = """
            { "isSuccess": false, "code": "MEMBER409_1", "message": "이미 사용 중인 이메일입니다.", "result": null }
            """;

    public static final String NICKNAME_DUPLICATED = """
            { "isSuccess": false, "code": "MEMBER409_2", "message": "이미 사용 중인 닉네임입니다.", "result": null }
            """;

    public static final String RATING_DUPLICATED = """
            { "isSuccess": false, "code": "RATING409_1", "message": "이미 이 영화에 평점을 남기셨습니다.", "result": null }
            """;

    public static final String FAVORITE_DUPLICATED = """
            { "isSuccess": false, "code": "FAVORITE409_1", "message": "이미 이 영화를 즐겨찾기하셨습니다.", "result": null }
            """;

    private SwaggerExamples() {
    }
}
