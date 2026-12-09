package com.example.takeaway.service;

import com.example.takeaway.common.BusinessException;
import com.example.takeaway.common.JwtUtil;
import com.example.takeaway.common.LoginAttemptService;
import com.example.takeaway.dto.PasswordDTO;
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

    public UserService(UserMapper userMapper,
                       BCryptPasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       LoginAttemptService loginAttemptService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.loginAttemptService = loginAttemptService;
    }

    /**
     * 注册：查重后把密码哈希成 BCrypt 再入库
     */
    public void register(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BusinessException("用户名和密码不能为空");
        }
        String username = user.getUsername().trim();
        if (userMapper.findByUsername(username) != null) {
            throw new BusinessException("用户名已存在");
        }
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userMapper.insert(user);
    }

    /**
     * 登录：用户名不存在和密码错误返回同一句提示，避免账号枚举
     */
    public UserLoginVO login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException("用户名和密码不能为空");
        }

        String account = username.trim();
        String attemptKey = LoginAttemptService.key("user", account);
        loginAttemptService.checkLocked(attemptKey);

        User user = userMapper.findByUsername(account);
        if (user == null || !passwordMatches(password, user)) {
            loginAttemptService.recordFailure(attemptKey);
            throw new BusinessException("用户名或密码错误");
        }

        loginAttemptService.clear(attemptKey);
        String token = jwtUtil.createUserToken(user.getId(), user.getUsername());
        return new UserLoginVO(token, user.getId(), user.getUsername(), user.getName());
    }

    /**
     * 查询当前登录用户，返回前抹掉密码哈希
     */
    public User getById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException("账号不存在，请重新登录");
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
            throw new BusinessException("账号不存在");
        }
        if (dto.getOldPassword() == null || !passwordMatches(dto.getOldPassword(), user)) {
            throw new BusinessException("原密码不正确");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 6) {
            throw new BusinessException("新密码至少 6 位");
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
