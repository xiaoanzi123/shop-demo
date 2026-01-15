package com.shop.user.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.common.exception.BusinessException;
import com.shop.common.utils.JwtUtils;
import com.shop.model.dto.LoginDTO;
import com.shop.model.dto.RegisterDTO;
import com.shop.model.entity.User;
import com.shop.model.vo.UserVO;
import com.shop.user.mapper.UserMapper;
import com.shop.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final JwtUtils jwtUtils;

    @Override
    public String login(LoginDTO loginDTO) {
        log.info("用户登录, phone: {}", loginDTO.getPhone());

        // 1. 查询用户
        User user = userMapper.selectByPhone(loginDTO.getPhone());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 2. 验证密码
        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        // 4. 生成Token
        String token = jwtUtils.generateToken(user.getId());

        // 5. 缓存用户信息
        String cacheKey = "user:" + user.getId();
        redisTemplate.opsForValue().set(cacheKey, user, 2, TimeUnit.HOURS);

        log.info("用户登录成功, userId: {}", user.getId());
        return token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean register(RegisterDTO registerDTO) {
        log.info("用户注册, phone: {}", registerDTO.getPhone());

        // 1. 检查手机号是否已注册
        User existUser = userMapper.selectByPhone(registerDTO.getPhone());
        if (existUser != null) {
            throw new BusinessException("手机号已被注册");
        }

        // 2. 检查用户名是否已存在
        User existUsername = userMapper.selectByUsername(registerDTO.getUsername());
        if (existUsername != null) {
            throw new BusinessException("用户名已存在");
        }

        // 3. 创建用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setStatus(1);

        int result = userMapper.insert(user);
        if (result > 0) {
            log.info("用户注册成功, userId: {}", user.getId());
            return true;
        }

        throw new BusinessException("注册失败");
    }

    @Override
    public UserVO getUserById(Long id) {
        log.info("获取用户信息, userId: {}", id);

        // 1. 先从缓存获取
        String cacheKey = "user:" + id;
        User cachedUser = (User) redisTemplate.opsForValue().get(cacheKey);
        if (cachedUser != null) {
            log.info("从缓存获取用户信息, userId: {}", id);
            return convertToVO(cachedUser);
        }

        // 2. 从数据库查询
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 3. 缓存用户信息
        redisTemplate.opsForValue().set(cacheKey, user, 2, TimeUnit.HOURS);

        return convertToVO(user);
    }

    /**
     * 转换为VO
     */
    private UserVO convertToVO(User user) {
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }
}
