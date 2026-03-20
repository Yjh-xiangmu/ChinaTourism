package com.tourism.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tourism.common.Result;
import com.tourism.entity.User;
import com.tourism.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    // 登录逻辑
    public Result<User> login(User user) {
        // 1. 根据用户名查询
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", user.getUsername());
        User dbUser = userMapper.selectOne(wrapper);

        // 2. 校验是否存在及密码
        if (dbUser == null) {
            return Result.error("用户不存在");
        }
        if (!dbUser.getPassword().equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        // 3. 登录成功，清除密码敏感信息再返回
        dbUser.setPassword(null);
        return Result.success(dbUser);
    }

    // 注册逻辑
    public Result<User> register(User user) {
        // 1. 检查用户名是否重复
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("用户名已存在，请换一个");
        }

        // 2. 补全默认信息
        if (!StringUtils.hasText(user.getNickname())) {
            user.setNickname("旅友_" + System.currentTimeMillis() % 10000);
        }
        if (!StringUtils.hasText(user.getAvatar())) {
            user.setAvatar("https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png");
        }
        user.setRole("USER");
        user.setCreateTime(LocalDateTime.now());

        // 3. 保存
        userMapper.insert(user);
        return Result.success(user);
    }
}