package com.example.takeaway.service;

import com.example.takeaway.common.ApiStatus;
import com.example.takeaway.common.BusinessException;
import com.example.takeaway.common.JwtUtil;
import com.example.takeaway.common.LoginAttemptService;
import com.example.takeaway.common.SmsCodeService;
import com.example.takeaway.dto.PasswordDTO;
import com.example.takeaway.dto.UserRegisterDTO;
import com.example.takeaway.mapper.UserMapper;
import com.example.takeaway.pojo.User;
import com.example.takeaway.vo.UserLoginVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 用户端业务逻辑：注册、登录、修改密码
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginAttemptService loginAttemptService;
    private final SmsCodeService smsCodeService;

    public UserService(UserMapper userMapper,
                       BCryptPasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       LoginAttemptService loginAttemptService,
                       SmsCodeService smsCodeService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.loginAttemptService = loginAttemptService;
        this.smsCodeService = smsCodeService;
    }

    /**
     * 注册：校验手机号验证码和账号查重后，把密码哈希成 BCrypt 再入库
     */
    public void register(UserRegisterDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().isBlank()
                || dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "用户名和密码不能为空");
        }
        if (dto.getPhone() == null || dto.getPhone().isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "请输入手机号");
        }
        String username = dto.getUsername().trim();
        String phone = dto.getPhone().trim();
        if (userMapper.findByUsername(username) != null) {
            throw new BusinessException(ApiStatus.CONFLICT, "用户名已存在");
        }
        if (userMapper.findByPhone(phone) != null) {
            throw new BusinessException(ApiStatus.CONFLICT, "该手机号已被注册");
        }
        smsCodeService.validate(phone, dto.getSmsCode());

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setPhone(phone);
        userMapper.insert(user);
    }

    /**
     * 登录：用户名不存在和密码错误返回同一句提示，避免账号枚举
     */
    public UserLoginVO login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "用户名和密码不能为空");
        }

        String account = username.trim();
        String attemptKey = LoginAttemptService.key("user", account);
        loginAttemptService.checkLocked(attemptKey);

        User user = userMapper.findByUsername(account);
        if (user == null || !passwordMatches(password, user)) {
            loginAttemptService.recordFailure(attemptKey);
            throw new BusinessException(ApiStatus.UNAUTHORIZED, "用户名或密码错误");
        }

        loginAttemptService.clear(attemptKey);
        String token = jwtUtil.createUserToken(user.getId(), user.getUsername());
        return new UserLoginVO(token, user.getId(), user.getUsername(), user.getName());
    }

    /**
     * 手机号验证码登录：验证码已由控制层校验，这里按手机号找用户并签发令牌
     */
    public UserLoginVO loginByPhone(String phone) {
        String normalized = phone == null ? "" : phone.trim();
        User user = userMapper.findByPhone(normalized);
        if (user == null) {
            throw new BusinessException(ApiStatus.UNAUTHORIZED, "该手机号未注册，请先注册");
        }
        String token = jwtUtil.createUserToken(user.getId(), user.getUsername());
        return new UserLoginVO(token, user.getId(), user.getUsername(), user.getName());
    }

    /**
     * 查询当前登录用户，返回前抹掉密码哈希
     */
    public User getById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(ApiStatus.UNAUTHORIZED, "账号不存在，请重新登录");
        }
        user.setPassword(null);
        return user;
    }

    /**
     * 修改密码：先验原密码，防止令牌被盗后直接改密占号
     */
    public void changePassword(Long id, PasswordDTO dto) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(ApiStatus.UNAUTHORIZED, "账号不存在");
        }
        if (dto.getOldPassword() == null || !passwordMatches(dto.getOldPassword(), user)) {
            throw new BusinessException(ApiStatus.UNPROCESSABLE_ENTITY, "原密码不正确");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 6) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "新密码至少 6 位");
        }
        userMapper.updatePassword(id, passwordEncoder.encode(dto.getNewPassword()));
    }

    /**
     * 新密码用 BCrypt 校验；升级前用 MD5 保存的旧账号验证通过后自动改成 BCrypt
     */
    private boolean passwordMatches(String rawPassword, User user) {
        String stored = user.getPassword();
        if (stored == null) {
            return false;
        }
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, stored);
        }
        String md5 = DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8));
        if (md5.equalsIgnoreCase(stored)) {
            userMapper.updatePassword(user.getId(), passwordEncoder.encode(rawPassword));
            return true;
        }
        return false;
    }
}
