package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tourism.common.Result;
import com.tourism.entity.*;
import com.tourism.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ugc")
@CrossOrigin // 允许跨域
public class UgcController {

    @Autowired
    private TravelLogMapper travelLogMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ScenicSpotMapper scenicSpotMapper;

    @Autowired
    private UgcCommentMapper commentMapper;

    @Autowired
    private UgcLikeMapper likeMapper;

    @Autowired
    private UgcCollectMapper collectMapper;

    // ================== 游客端：内容生产与浏览 ==================

    /**
     * 1. 发布游记
     */
    @PostMapping("/publish")
    public Result<?> publish(@RequestBody TravelLog log) {
        if (log.getUserId() == null) {
            return Result.error("请先登录");
        }
        log.setPublishTime(LocalDateTime.now());
        // 设为 0 表示需要审核，设为 1 表示直接发布
        log.setStatus(0);

        travelLogMapper.insert(log);
        return Result.success("发布成功，等待审核");
    }

    /**
     * 2. 获取社区广场列表 (只看审核通过的)
     */
    @GetMapping("/community-list")
    public Result<List<TravelLog>> getCommunityList() {
        QueryWrapper<TravelLog> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 只查审核通过的
        wrapper.orderByDesc("publish_time");

        return Result.success(populateUserInfo(travelLogMapper.selectList(wrapper)));
    }

    /**
     * 3. 获取帖子详情 (包含评论、互动状态) - 核心接口
     * @param id 帖子ID
     * @param userId 当前查看的用户ID (可选，用于判断是否点赞过)
     */
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        // A. 帖子基本信息
        TravelLog post = travelLogMapper.selectById(id);
        if (post == null) return Result.error("帖子不存在");

        // 填作者信息
        User author = userMapper.selectById(post.getUserId());
        post.setUserNickname(author != null ? author.getNickname() : "未知");
        post.setUserAvatar(author != null ? author.getAvatar() : "");
        // 填景点名
        if (post.getSpotId() != null) {
            ScenicSpot spot = scenicSpotMapper.selectById(post.getSpotId());
            if (spot != null) post.setSpotName(spot.getName());
        }

        // B. 评论列表
        QueryWrapper<UgcComment> commentQw = new QueryWrapper<>();
        commentQw.eq("post_id", id).orderByDesc("create_time");
        List<UgcComment> comments = commentMapper.selectList(commentQw);
        // 填评论人信息
        comments.forEach(c -> {
            User u = userMapper.selectById(c.getUserId());
            if (u != null) {
                c.setNickname(u.getNickname());
                c.setAvatar(u.getAvatar());
            } else {
                c.setNickname("未知用户");
            }
        });

        // C. 互动状态 (当前用户是否点赞/收藏)
        boolean isLiked = false;
        boolean isCollected = false;
        if (userId != null) {
            QueryWrapper<UgcLike> likeQw = new QueryWrapper<>();
            likeQw.eq("post_id", id).eq("user_id", userId);
            isLiked = likeMapper.selectCount(likeQw) > 0;

            QueryWrapper<UgcCollect> collectQw = new QueryWrapper<>();
            collectQw.eq("post_id", id).eq("user_id", userId);
            isCollected = collectMapper.selectCount(collectQw) > 0;
        }

        // D. 统计数量
        Long likeCount = likeMapper.selectCount(new QueryWrapper<UgcLike>().eq("post_id", id));
        Long collectCount = collectMapper.selectCount(new QueryWrapper<UgcCollect>().eq("post_id", id));

        // 组装返回
        Map<String, Object> map = new HashMap<>();
        map.put("post", post);
        map.put("comments", comments);
        map.put("isLiked", isLiked);
        map.put("isCollected", isCollected);
        map.put("likeCount", likeCount);
        map.put("collectCount", collectCount);

        return Result.success(map);
    }

    // ================== 游客端：互动操作 ==================

    /**
     * 4. 发送评论
     */
    @PostMapping("/comment/add")
    public Result<?> addComment(@RequestBody UgcComment comment) {
        if (comment.getUserId() == null) return Result.error("请先登录");
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
        return Result.success();
    }

    /**
     * 5. 点赞 / 取消点赞
     */
    @PostMapping("/like")
    public Result<?> toggleLike(@RequestBody UgcLike like) {
        if (like.getUserId() == null) return Result.error("请先登录");
        QueryWrapper<UgcLike> qw = new QueryWrapper<>();
        qw.eq("post_id", like.getPostId()).eq("user_id", like.getUserId());

        if (likeMapper.delete(qw) > 0) {
            return Result.success("取消点赞");
        } else {
            likeMapper.insert(like);
            return Result.success("点赞成功");
        }
    }

    /**
     * 6. 收藏 / 取消收藏
     */
    @PostMapping("/collect")
    public Result<?> toggleCollect(@RequestBody UgcCollect collect) {
        if (collect.getUserId() == null) return Result.error("请先登录");
        QueryWrapper<UgcCollect> qw = new QueryWrapper<>();
        qw.eq("post_id", collect.getPostId()).eq("user_id", collect.getUserId());

        if (collectMapper.delete(qw) > 0) {
            return Result.success("取消收藏");
        } else {
            collectMapper.insert(collect);
            return Result.success("收藏成功");
        }
    }

    // ================== 管理员接口 ==================

    /**
     * 7. 管理员获取所有列表 (包括审核中、已拒绝的)
     */
    @GetMapping("/admin/list")
    public Result<List<TravelLog>> getAdminList() {
        QueryWrapper<TravelLog> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("publish_time");
        return Result.success(populateUserInfo(travelLogMapper.selectList(wrapper)));
    }

    /**
     * 8. 审核操作
     * status: 1=通过, 2=拒绝
     */
    @PostMapping("/admin/audit")
    public Result<?> audit(@RequestBody TravelLog log) {
        TravelLog dbLog = new TravelLog();
        dbLog.setId(log.getId());
        dbLog.setStatus(log.getStatus());
        travelLogMapper.updateById(dbLog);
        return Result.success();
    }

    /**
     * 9. 删除帖子
     */
    @DeleteMapping("/admin/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        // 级联删除相关的评论、点赞、收藏数据可以放在这里，目前简单处理只删帖子
        travelLogMapper.deleteById(id);
        return Result.success();
    }

    // --- 辅助方法：填充用户信息和景点名称 ---
    private List<TravelLog> populateUserInfo(List<TravelLog> list) {
        for (TravelLog item : list) {
            // 填用户
            User user = userMapper.selectById(item.getUserId());
            if (user != null) {
                item.setUserNickname(user.getNickname());
                item.setUserAvatar(user.getAvatar());
            } else {
                item.setUserNickname("未知用户");
            }
            // 填景点
            if (item.getSpotId() != null) {
                ScenicSpot spot = scenicSpotMapper.selectById(item.getSpotId());
                if (spot != null) {
                    item.setSpotName(spot.getName());
                }
            }
        }
        return list;
    }
}