
package com.ruoyi.cook.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.cook.auth.dto.LoginRequest;
import com.ruoyi.cook.auth.dto.RegisterRequest;
import com.ruoyi.cook.auth.service.ICookAuthService;
import com.ruoyi.cook.auth.vo.LoginResponse;
import com.ruoyi.cook.auth.vo.SendCodeResponse;
import com.ruoyi.cook.auth.vo.UserInfoVO;
import com.ruoyi.cook.auth.domain.CookVerificationCodes;
import com.ruoyi.cook.auth.mapper.CookVerificationCodesMapper;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import com.ruoyi.common.security.service.TokenService;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import com.ruoyi.cook.community.domain.CookPosts;
import com.ruoyi.cook.community.mapper.CookPostsMapper;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import com.ruoyi.cook.interaction.domain.CookComments;
import com.ruoyi.cook.interaction.mapper.CookCommentsMapper;
import com.ruoyi.cook.interaction.domain.CookContentInteractions;
import com.ruoyi.cook.interaction.mapper.CookContentInteractionsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.Date;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class CookAuthServiceImpl implements ICookAuthService {

    private final CookVerificationCodesMapper cookVerificationCodesMapper;
    private final CookUsersMapper cookUsersMapper;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    private final CookPostsMapper cookPostsMapper;
    private final CookRecipesMapper cookRecipesMapper;
    private final CookCommentsMapper cookCommentsMapper;
    private final CookContentInteractionsMapper cookContentInteractionsMapper;

    private static final String[] ALLOWED_SCENES = {"login", "register", "reset_password"};

    @Override
    public SendCodeResponse sendCode(String phone, String scene) {
        // 校验 scene 白名单
        if (scene == null || !java.util.Arrays.asList(ALLOWED_SCENES).contains(scene)) {
            throw new ServiceException("无效的验证码场景类型，支持: login, register, reset_password");
        }

        String code = generateCode();
        CookVerificationCodes verificationCode = new CookVerificationCodes();
        verificationCode.setPhone(phone);
        verificationCode.setCode(code);
        verificationCode.setScene(scene);
        verificationCode.setExpiresAt(new Date(System.currentTimeMillis() + 5 * 60 * 1000));
        verificationCode.setCreatedAt(new Date());

        cookVerificationCodesMapper.insert(verificationCode);

        log.info("发送验证码: phone={}, scene={}, code={}", phone, scene, code);

        // 返回验证码信息给前端（开发测试环境）
        return SendCodeResponse.builder()
                .phone(phone)
                .code(code)  // 直接返回验证码
                .expiresIn(5)
                .message("验证码发送成功")
                .build();
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        CookUsers user = null;

        if (request.getCode() != null && !request.getCode().isEmpty()) {
            CookVerificationCodes verificationCode = cookVerificationCodesMapper.selectOne(
                    new LambdaQueryWrapper<CookVerificationCodes>()
                            .eq(CookVerificationCodes::getPhone, request.getPhone())
                            .eq(CookVerificationCodes::getCode, request.getCode())
                            .eq(CookVerificationCodes::getScene, "login")
                            .gt(CookVerificationCodes::getExpiresAt, new Date())
            );

            if (verificationCode == null) {
                throw new ServiceException("验证码无效或已过期");
            }

            user = cookUsersMapper.selectOne(
                    new LambdaQueryWrapper<CookUsers>()
                            .eq(CookUsers::getPhone, request.getPhone())
            );
        } else if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user = cookUsersMapper.selectOne(
                    new LambdaQueryWrapper<CookUsers>()
                            .eq(CookUsers::getPhone, request.getPhone())
            );

            if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                throw new ServiceException("手机号或密码错误");
            }
        } else {
            throw new ServiceException("请提供验证码或密码");
        }

        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        // 封禁检查：status 字段存储的是字符串 "normal" / "banned" 等
        if ("banned".equals(user.getStatus())) {
            throw new ServiceException("账号已被封禁，请联系管理员");
        }

        return buildLoginResponse(user);
    }

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ServiceException("两次输入的密码不一致");
        }

        CookVerificationCodes verificationCode = cookVerificationCodesMapper.selectOne(
                new LambdaQueryWrapper<CookVerificationCodes>()
                        .eq(CookVerificationCodes::getPhone, request.getPhone())
                        .eq(CookVerificationCodes::getCode, request.getCode())
                        .eq(CookVerificationCodes::getScene, "register")
                        .gt(CookVerificationCodes::getExpiresAt, new Date())
        );

        if (verificationCode == null) {
            throw new ServiceException("验证码无效或已过期");
        }

        CookUsers existingUser = cookUsersMapper.selectOne(
                new LambdaQueryWrapper<CookUsers>()
                        .eq(CookUsers::getPhone, request.getPhone())
        );

        if (existingUser != null) {
            throw new ServiceException("该手机号已注册");
        }

        CookUsers user = new CookUsers();
        user.setPhone(request.getPhone());
        user.setNickname(request.getNickname());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setStatus("normal");
        user.setCreatedAt(new Date());

        cookUsersMapper.insert(user);

        return buildLoginResponse(user);
    }

    @Override
    @Transactional
    public void resetPassword(String phone, String code, String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new ServiceException("两次输入的密码不一致");
        }

        CookVerificationCodes verificationCode = cookVerificationCodesMapper.selectOne(
                new LambdaQueryWrapper<CookVerificationCodes>()
                        .eq(CookVerificationCodes::getPhone, phone)
                        .eq(CookVerificationCodes::getCode, code)
                        .eq(CookVerificationCodes::getScene, "reset_password")
                        .gt(CookVerificationCodes::getExpiresAt, new Date())
        );

        if (verificationCode == null) {
            throw new ServiceException("验证码无效或已过期");
        }

        CookUsers user = cookUsersMapper.selectOne(
                new LambdaQueryWrapper<CookUsers>()
                        .eq(CookUsers::getPhone, phone)
        );

        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        user.setPasswordHash(passwordEncoder.encode(password));
        cookUsersMapper.updateById(user);
    }

    @Override
    public UserInfoVO getUserInfo(Long userId) {
        CookUsers user = cookUsersMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatarUrl());
        vo.setStatus(user.getStatus());
        vo.setIntroduction(user.getBio());
        vo.setRegion(user.getRegion());
        vo.setBirthday(user.getBirthday());
        vo.setGender(user.getGender());

        // 作品数 = 已发布动态 + 已发布菜谱
        Long postCount = cookPostsMapper.selectCount(
                new LambdaQueryWrapper<CookPosts>()
                        .eq(CookPosts::getUserId, userId)
                        .eq(CookPosts::getStatus, "published")
                        .isNull(CookPosts::getDeletedAt));
        Long recipeCount = cookRecipesMapper.selectCount(
                new LambdaQueryWrapper<CookRecipes>()
                        .eq(CookRecipes::getAuthorId, userId)
                        .eq(CookRecipes::getReviewStatus, "published")
                        .isNull(CookRecipes::getDeletedAt));
        vo.setWorkCount(postCount + recipeCount);


        // 粉丝数 = target_id 是当前用户 且 status=active 的 follow 记录
        Long fansCount = cookContentInteractionsMapper.selectCount(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getTargetId, userId)
                        .eq(CookContentInteractions::getStatus, "active"));
        vo.setFansCount(fansCount);

        // 关注数 = user_id 是当前用户 且 status=active 的 follow 记录
        Long followCount = cookContentInteractionsMapper.selectCount(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getStatus, "active"));
        vo.setFollowCount(followCount);

        // 获赞数 = 动态like_count + 菜谱like_count + 评论like_count
        Long likedCount = sumLikeCount(userId);
        vo.setLikedCount(likedCount);

        return vo;
    }


    @Override
    public void logout() {
        LoginUser loginUser = tokenService.getLoginUser();
        if (loginUser != null) {
            tokenService.delLoginUser(loginUser.getToken());
        }
    }

    private LoginResponse buildLoginResponse(CookUsers user) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserid(user.getId());
        loginUser.setUsername(user.getPhone());
        loginUser.setToken(IdUtils.fastUUID());

        // 创建 SysUser 对象
        SysUser sysUser = new SysUser();
        sysUser.setUserId(user.getId());
        sysUser.setUserName(user.getPhone());
        sysUser.setNickName(user.getNickname());
        loginUser.setSysUser(sysUser);

        Map<String, Object> tokenMap = tokenService.createToken(loginUser);

        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId().toString());
        response.setPhone(user.getPhone());
        response.setNickname(user.getNickname());
        response.setAccessToken((String) tokenMap.get("access_token"));
        response.setExpiresIn((Long) tokenMap.get("expires_in") * 60L);
        return response;
    }

    private Long sumLikeCount(Long userId) {
        Long postLikes = cookPostsMapper.selectList(
                        new LambdaQueryWrapper<CookPosts>()
                                .select(CookPosts::getLikeCount)
                                .eq(CookPosts::getUserId, userId)
                                .isNull(CookPosts::getDeletedAt))
                .stream().mapToLong(p -> p.getLikeCount() == null ? 0L : p.getLikeCount()).sum();

        Long recipeLikes = cookRecipesMapper.selectList(
                        new LambdaQueryWrapper<CookRecipes>()
                                .select(CookRecipes::getLikeCount)
                                .eq(CookRecipes::getAuthorId, userId)
                                .isNull(CookRecipes::getDeletedAt))
                .stream().mapToLong(r -> r.getLikeCount() == null ? 0L : r.getLikeCount()).sum();

        Long commentLikes = cookCommentsMapper.selectList(
                        new LambdaQueryWrapper<CookComments>()
                                .select(CookComments::getLikeCount)
                                .eq(CookComments::getUserId, userId)
                                .isNull(CookComments::getDeletedAt))
                .stream().mapToLong(c -> c.getLikeCount() == null ? 0L : c.getLikeCount()).sum();

        return postLikes + recipeLikes + commentLikes;
    }


    private String generateCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
