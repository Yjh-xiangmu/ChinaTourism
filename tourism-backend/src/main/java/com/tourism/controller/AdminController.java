package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tourism.common.Result;
import com.tourism.entity.Feedback;
import com.tourism.entity.User;
import com.tourism.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {

    @Autowired private UserMapper userMapper;
    @Autowired private ScenicSpotMapper scenicSpotMapper;
    @Autowired private TravelLogMapper travelLogMapper;
    @Autowired private FeedbackMapper feedbackMapper;

    // 1. 数据概览
    @GetMapping("/stats")
    public Result<Map<String, Long>> getStats() {
        Map<String, Long> map = new HashMap<>();
        map.put("userCount", userMapper.selectCount(null));
        map.put("spotCount", scenicSpotMapper.selectCount(null));
        map.put("logCount", travelLogMapper.selectCount(null));
        map.put("feedbackCount", feedbackMapper.selectCount(null));
        return Result.success(map);
    }

    // 2. 用户管理 - 获取列表
    @GetMapping("/user/list")
    public Result<List<User>> getUserList() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        List<User> list = userMapper.selectList(wrapper);
        // 清除密码敏感信息
        list.forEach(u -> u.setPassword(null));
        return Result.success(list);
    }

    // 3. 用户管理 - 封禁/解封
    @PostMapping("/user/status")
    public Result<?> updateUserStatus(@RequestBody User user) {
        if (user.getId() == null || user.getStatus() == null) {
            return Result.error("参数错误");
        }
        // 只更新状态字段
        User dbUser = new User();
        dbUser.setId(user.getId());
        dbUser.setStatus(user.getStatus());
        userMapper.updateById(dbUser);
        return Result.success("状态更新成功");
    }

    // 4. 用户管理 - 重置密码
    @PostMapping("/user/reset-pwd")
    public Result<?> resetPassword(@RequestBody User user) {
        User dbUser = new User();
        dbUser.setId(user.getId());
        dbUser.setPassword("123456"); // 默认重置为 123456
        userMapper.updateById(dbUser);
        return Result.success("密码已重置为 123456");
    }

    // 5. 反馈管理 - 获取列表
    @GetMapping("/feedback/list")
    public Result<List<Feedback>> getFeedbackList() {
        QueryWrapper<Feedback> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        return Result.success(feedbackMapper.selectList(wrapper));
    }
}