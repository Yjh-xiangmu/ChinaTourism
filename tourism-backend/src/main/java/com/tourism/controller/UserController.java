package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tourism.common.Result;
import com.tourism.entity.*;
import com.tourism.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {

    @Autowired private UserMapper userMapper;
    @Autowired private TravelLogMapper travelLogMapper;
    @Autowired private UgcCollectMapper collectMapper;
    @Autowired private UserFootprintMapper footprintMapper;
    @Autowired private FeedbackMapper feedbackMapper;
    @Autowired private ScenicSpotMapper scenicSpotMapper;

    // 1. 获取最新个人信息 (刷新页面用)
    @GetMapping("/info")
    public Result<User> getInfo(@RequestParam Long userId) {
        User user = userMapper.selectById(userId);
        user.setPassword(null); // 不返回密码
        return Result.success(user);
    }

    // 2. 修改资料
    @PostMapping("/update")
    public Result<?> update(@RequestBody User user) {
        if (user.getId() == null) return Result.error("ID不能为空");
        // 如果密码为空，表示不修改密码，设为null避免覆盖
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword(null);
        }
        userMapper.updateById(user);
        return Result.success("修改成功");
    }

    // 3. 我的发布
    @GetMapping("/my-posts")
    public Result<List<TravelLog>> getMyPosts(@RequestParam Long userId) {
        QueryWrapper<TravelLog> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).orderByDesc("publish_time");
        return Result.success(travelLogMapper.selectList(qw));
    }

    // 4. 我的收藏 (帖子)
    @GetMapping("/my-collects")
    public Result<List<TravelLog>> getMyCollects(@RequestParam Long userId) {
        // 先查收藏关联表
        List<UgcCollect> collects = collectMapper.selectList(new QueryWrapper<UgcCollect>().eq("user_id", userId));
        List<TravelLog> logs = new ArrayList<>();
        for (UgcCollect c : collects) {
            TravelLog log = travelLogMapper.selectById(c.getPostId());
            if (log != null) logs.add(log);
        }
        return Result.success(logs);
    }

    // 5. 我的足迹
    @GetMapping("/my-footprints")
    public Result<List<UserFootprint>> getMyFootprints(@RequestParam Long userId) {
        QueryWrapper<UserFootprint> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).orderByDesc("create_time").last("LIMIT 20"); // 只看最近20条
        List<UserFootprint> list = footprintMapper.selectList(qw);

        // 填充景点信息
        for (UserFootprint fp : list) {
            fp.setSpot(scenicSpotMapper.selectById(fp.getSpotId()));
        }
        return Result.success(list);
    }

    // 6. 提交反馈
    @PostMapping("/feedback")
    public Result<?> addFeedback(@RequestBody Feedback feedback) {
        feedback.setCreateTime(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        return Result.success("反馈已提交，感谢您的建议！");
    }
}