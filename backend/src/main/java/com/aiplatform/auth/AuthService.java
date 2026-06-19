package com.aiplatform.auth;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.common.JwtUtils;
import com.aiplatform.user.User;
import com.aiplatform.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public LoginResponse register(RegisterRequest req) {
        if (userService.findByUsername(req.getUsername()) != null) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setNickname(req.getNickname() == null ? req.getUsername() : req.getNickname());
        u.setRole(req.getRole());
        u.setEmail(req.getEmail());
        u.setPhone(req.getPhone());
        u.setStatus("ACTIVE");
        u.setCreatedAt(OffsetDateTime.now());
        u.setUpdatedAt(OffsetDateTime.now());
        userService.save(u);
        return loginResponse(u);
    }

    public LoginResponse login(LoginRequest req) {
        User u = userService.findByUsername(req.getUsername());
        if (u == null) throw new BizException(ErrorCode.BAD_CREDENTIAL);
        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            throw new BizException(ErrorCode.BAD_CREDENTIAL);
        }
        if (!"ACTIVE".equals(u.getStatus())) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }
        return loginResponse(u);
    }

    private LoginResponse loginResponse(User u) {
        String token = jwtUtils.generate(u.getId(), u.getUsername(), u.getRole());
        return new LoginResponse(token, u.getId(), u.getUsername(), u.getRole(), u.getNickname());
    }
}
