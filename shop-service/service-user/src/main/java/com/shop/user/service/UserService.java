package com.shop.user.service;

import com.shop.model.dto.LoginDTO;
import com.shop.model.dto.RegisterDTO;
import com.shop.model.vo.UserVO;

/**
 * 用户服务接口
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
public interface UserService {

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return JWT Token
     */
    String login(LoginDTO loginDTO);

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @return 是否成功
     */
    Boolean register(RegisterDTO registerDTO);

    /**
     * 根据ID获取用户信息
     *
     * @param id 用户ID
     * @return 用户信息
     */
    UserVO getUserById(Long id);
}
