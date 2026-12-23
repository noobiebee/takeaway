package com.example.takeaway.service;

import com.example.takeaway.common.ApiStatus;
import com.example.takeaway.common.BusinessException;
import com.example.takeaway.common.JwtUtil;
import com.example.takeaway.common.LoginAttemptService;
import com.example.takeaway.dto.PasswordDTO;
import com.example.takeaway.mapper.MerchantMapper;
import com.example.takeaway.pojo.Merchant;
import com.example.takeaway.vo.MerchantLoginVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 商户端业务逻辑：注册、登录、修改密码
 */
@Service
public class MerchantService {

    private final MerchantMapper merchantMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginAttemptService loginAttemptService;

    public MerchantService(MerchantMapper merchantMapper,
                           BCryptPasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil,
                           LoginAttemptService loginAttemptService) {
        this.merchantMapper = merchantMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.loginAttemptService = loginAttemptService;
    }

    /**
     * 注册：查重后把密码哈希成 BCrypt 再入库
     */
    public void register(Merchant merchant) {
        if (merchant.getUsername() == null || merchant.getUsername().isBlank()
                || merchant.getPassword() == null || merchant.getPassword().isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "账号和密码不能为空");
        }
        String username = merchant.getUsername().trim();
        if (merchantMapper.findByUsername(username) != null) {
            throw new BusinessException(ApiStatus.CONFLICT, "该商户账号已存在");
        }
        merchant.setUsername(username);
        merchant.setPassword(passwordEncoder.encode(merchant.getPassword()));
        merchantMapper.insert(merchant);
    }

    /**
     * 登录：账号不存在和密码错误返回同一句提示，避免账号枚举
     */
    public MerchantLoginVO login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "账号和密码不能为空");
        }

        String account = username.trim();
        String attemptKey = LoginAttemptService.key("merchant", account);
        loginAttemptService.checkLocked(attemptKey);

        Merchant merchant = merchantMapper.findByUsername(account);
        if (merchant == null || !passwordMatches(password, merchant)) {
            loginAttemptService.recordFailure(attemptKey);
            throw new BusinessException(ApiStatus.UNAUTHORIZED, "账号或密码错误");
        }

        loginAttemptService.clear(attemptKey);
        String token = jwtUtil.createMerchantToken(merchant.getId(), merchant.getUsername(), merchant.getShopName());
        return new MerchantLoginVO(token, merchant.getId(), merchant.getUsername(), merchant.getShopName());
    }

    /**
     * 查询当前登录商户，返回前抹掉密码哈希
     */
    public Merchant getById(Long id) {
        Merchant merchant = merchantMapper.findById(id);
        if (merchant == null) {
            throw new BusinessException(ApiStatus.UNAUTHORIZED, "账号不存在，请重新登录");
        }
        merchant.setPassword(null);
        return merchant;
    }

    /**
     * 修改密码：先验原密码，防止令牌被盗后直接改密占号
     */
    public void changePassword(Long id, PasswordDTO dto) {
        Merchant merchant = merchantMapper.findById(id);
        if (merchant == null) {
            throw new BusinessException(ApiStatus.UNAUTHORIZED, "账号不存在");
        }
        if (dto.getOldPassword() == null || !passwordMatches(dto.getOldPassword(), merchant)) {
            throw new BusinessException(ApiStatus.UNPROCESSABLE_ENTITY, "原密码不正确");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 6) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "新密码至少 6 位");
        }
        merchantMapper.updatePassword(id, passwordEncoder.encode(dto.getNewPassword()));
    }

    /**
     * 新密码用 BCrypt 校验；升级前用 MD5 保存的旧账号验证通过后自动改成 BCrypt
     */
    private boolean passwordMatches(String rawPassword, Merchant merchant) {
        String stored = merchant.getPassword();
        if (stored == null) {
            return false;
        }
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, stored);
        }
        String md5 = DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8));
        if (md5.equalsIgnoreCase(stored)) {
            merchantMapper.updatePassword(merchant.getId(), passwordEncoder.encode(rawPassword));
            return true;
        }
        return false;
    }
}
