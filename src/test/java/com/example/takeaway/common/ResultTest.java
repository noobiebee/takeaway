package com.example.takeaway.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResultTest {

    @Test
    void successUses200() {
        assertEquals(200, Result.success().getCode());
    }

    @Test
    void createdUses201() {
        assertEquals(201, Result.created("创建成功", null).getCode());
    }

    @Test
    void businessErrorKeepsStatusAndMessage() {
        Result<Void> result = Result.error(ApiStatus.UNPROCESSABLE_ENTITY, "业务失败");
        assertEquals(422, result.getCode());
        assertEquals("业务失败", result.getMsg());
    }

    @Test
    void blankMessageUsesStatusDefaultMessage() {
        Result<Void> result = Result.error(ApiStatus.NOT_FOUND, " ");
        assertEquals(404, result.getCode());
        assertEquals("资源不存在", result.getMsg());
    }

    @Test
    void statusCodesFollowHttpStandard() {
        assertEquals(200, ApiStatus.SUCCESS.getCode());
        assertEquals(201, ApiStatus.CREATED.getCode());
        assertEquals(400, ApiStatus.BAD_REQUEST.getCode());
        assertEquals(401, ApiStatus.UNAUTHORIZED.getCode());
        assertEquals(403, ApiStatus.FORBIDDEN.getCode());
        assertEquals(404, ApiStatus.NOT_FOUND.getCode());
        assertEquals(405, ApiStatus.METHOD_NOT_ALLOWED.getCode());
        assertEquals(409, ApiStatus.CONFLICT.getCode());
        assertEquals(422, ApiStatus.UNPROCESSABLE_ENTITY.getCode());
        assertEquals(423, ApiStatus.LOCKED.getCode());
        assertEquals(415, ApiStatus.UNSUPPORTED_MEDIA_TYPE.getCode());
        assertEquals(500, ApiStatus.INTERNAL_SERVER_ERROR.getCode());
    }
}
