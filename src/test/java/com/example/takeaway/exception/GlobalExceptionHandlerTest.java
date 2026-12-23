package com.example.takeaway.exception;

import com.example.takeaway.common.ApiStatus;
import com.example.takeaway.common.BusinessException;
import com.example.takeaway.common.Result;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void businessExceptionUsesItsOwnStatus() {
        ResponseEntity<Result<Void>> response =
                handler.handleBusiness(new BusinessException(ApiStatus.UNAUTHORIZED, "未登录"));

        assertEquals(401, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(401, response.getBody().getCode());
        assertEquals("未登录", response.getBody().getMsg());
    }

    @Test
    void defaultBusinessExceptionUses422() {
        ResponseEntity<Result<Void>> response =
                handler.handleBusiness(new BusinessException("业务失败"));

        assertEquals(422, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(422, response.getBody().getCode());
    }

    @Test
    void duplicateKeyUses409() {
        ResponseEntity<Result<Void>> response =
                handler.handleDuplicate(new DuplicateKeyException("duplicate"));

        assertEquals(409, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().getCode());
    }

    @Test
    void illegalArgumentUses400() {
        ResponseEntity<Result<Void>> response =
                handler.handleIllegalArgument(new IllegalArgumentException("参数错误"));

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
    }

    @Test
    void lockedUses423() {
        ResponseEntity<Result<Void>> response =
                handler.handleBusiness(new BusinessException(ApiStatus.LOCKED, "账号已锁定"));

        assertEquals(423, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(423, response.getBody().getCode());
    }

    @Test
    void unexpectedExceptionUses500() {
        ResponseEntity<Result<Void>> response =
                handler.handleException(new RuntimeException("boom"));

        assertEquals(500, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getCode());
        assertEquals("服务器内部错误", response.getBody().getMsg());
    }
}
