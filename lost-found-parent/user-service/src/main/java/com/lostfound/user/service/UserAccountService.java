package com.lostfound.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lostfound.user.dto.AuthTokenResponse;
import com.lostfound.user.dto.LoginRequest;
import com.lostfound.user.dto.RegisterRequest;
import com.lostfound.user.dto.UpdateNicknameRequest;
import com.lostfound.user.dto.UpdatePasswordRequest;
import com.lostfound.user.dto.UserProfileResponse;
import com.lostfound.user.entity.User;
import com.lostfound.user.entity.UserRole;
import com.lostfound.user.exception.ApiException;
import com.lostfound.user.mapper.UserMapper;
import com.lostfound.user.mapper.UserRoleMapper;
import com.lostfound.user.security.JwtTokenProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserAccountService {

    private static final String DEFAULT_ROLE = "USER";

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public UserAccountService(
            UserMapper userMapper,
            UserRoleMapper userRoleMapper,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public UserProfileResponse register(RegisterRequest request) {
        String username = normalize(request.getUsername());
        if (existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "用户名已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(normalize(request.getNickname()));
        user.setStatus("ACTIVE");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);

        UserRole role = new UserRole();
        role.setUserId(user.getId());
        role.setRoleCode(DEFAULT_ROLE);
        role.setCreatedAt(now);
        userRoleMapper.insert(role);

        return toProfile(user, List.of(DEFAULT_ROLE));
    }

    public AuthTokenResponse login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, normalize(request.getUsername()))
                .last("LIMIT 1"));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "当前账号不可用");
        }

        List<String> roles = listRoles(user.getId());
        String token = jwtTokenProvider.createToken(user, roles);
        return new AuthTokenResponse(token, "Bearer", jwtTokenProvider.getExpireSeconds(), toProfile(user, roles));
    }

    public UserProfileResponse getById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        return toProfile(user, listRoles(userId));
    }

    @Transactional
    public AuthTokenResponse updateNickname(Long userId, UpdateNicknameRequest request) {
        User user = requireUser(userId);
        user.setNickname(normalize(request.getNickname()));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return issueAuthToken(user);
    }

    @Transactional
    public AuthTokenResponse updatePassword(Long userId, UpdatePasswordRequest request) {
        User user = requireUser(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "当前密码不正确");
        }

        String newPassword = request.getNewPassword().trim();
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "新密码不能与当前密码相同");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return issueAuthToken(user);
    }

    private boolean existsByUsername(String username) {
        return userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)) > 0;
    }

    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    private List<String> listRoles(Long userId) {
        return userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
                        .orderByAsc(UserRole::getId))
                .stream()
                .map(UserRole::getRoleCode)
                .toList();
    }

    private AuthTokenResponse issueAuthToken(User user) {
        List<String> roles = listRoles(user.getId());
        String token = jwtTokenProvider.createToken(user, roles);
        return new AuthTokenResponse(token, "Bearer", jwtTokenProvider.getExpireSeconds(), toProfile(user, roles));
    }

    private UserProfileResponse toProfile(User user, List<String> roles) {
        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setStatus(user.getStatus());
        response.setRoles(roles);
        return response;
    }

    private String normalize(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        return value.trim();
    }
}
