package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tourism.common.Result;
import com.tourism.entity.*;
import com.tourism.mapper.*;
import com.tourism.service.ScenicSpotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping
@CrossOrigin // 允许所有来源跨域
public class ScenicSpotController {

    @Autowired
    private ScenicSpotService scenicSpotService;

    @Autowired
    private ScenicSpotMapper scenicSpotMapper; // 管理员景点管理

    @Autowired
    private SpotHotelMapper hotelMapper; // 周边酒店

    @Autowired
    private SpotFoodMapper foodMapper; // 周边美食

    @Autowired
    private TravelLogMapper travelLogMapper; // 游记

    @Autowired
    private UserMapper userMapper; // 用户信息

    @Autowired
    private UserFootprintMapper footprintMapper; // 【新增】足迹记录

    // ================== 游客端接口 (/spot) ==================

    /**
     * 1. 获取景点列表 (支持 城市/分类/关键词 筛选)
     * URL: /spot/list
     */
    @GetMapping("/spot/list")
    public Result<List<ScenicSpot>> getList(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword
    ) {
        return scenicSpotService.getList(city, category, keyword);
    }

    /**
     * 2. 获取景点详情 (基本信息) + 【自动记录足迹】
     * URL: /spot/detail/{id}
     */
    @GetMapping("/spot/detail/{id}")
    public Result<ScenicSpot> getDetail(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        // --- 核心新增：记录足迹 ---
        if (userId != null) {
            try {
                // 简单的记录逻辑：每次访问都记录（按时间倒序排就是最近访问）
                // 生产环境通常会做去重（比如今天看过了就不再记），这里为了演示效果直接插入
                UserFootprint fp = new UserFootprint();
                fp.setUserId(userId);
                fp.setSpotId(id);
                fp.setCreateTime(LocalDateTime.now());
                footprintMapper.insert(fp);
            } catch (Exception e) {
                // 记录足迹失败不应影响用户查看详情，忽略异常
                System.err.println("足迹记录失败: " + e.getMessage());
            }
        }
        // -----------------------

        return scenicSpotService.getDetail(id);
    }

    /**
     * 3. 获取周边住宿列表
     * URL: /spot/hotels/{spotId}
     */
    @GetMapping("/spot/hotels/{spotId}")
    public Result<List<SpotHotel>> getHotels(@PathVariable Long spotId) {
        QueryWrapper<SpotHotel> wrapper = new QueryWrapper<>();
        wrapper.eq("spot_id", spotId);
        // 按价格升序，便宜的在前
        wrapper.orderByAsc("price");
        return Result.success(hotelMapper.selectList(wrapper));
    }

    /**
     * 4. 获取周边美食列表
     * URL: /spot/foods/{spotId}
     */
    @GetMapping("/spot/foods/{spotId}")
    public Result<List<SpotFood>> getFoods(@PathVariable Long spotId) {
        QueryWrapper<SpotFood> wrapper = new QueryWrapper<>();
        wrapper.eq("spot_id", spotId);
        return Result.success(foodMapper.selectList(wrapper));
    }

    /**
     * 5. 获取相关游记 (旅友·实探)
     * URL: /spot/ugc/{spotId}
     */
    @GetMapping("/spot/ugc/{spotId}")
    public Result<List<TravelLog>> getUgc(@PathVariable Long spotId) {
        QueryWrapper<TravelLog> wrapper = new QueryWrapper<>();
        wrapper.eq("spot_id", spotId);
        wrapper.eq("status", 1); // 只查审核通过(1)的帖子
        wrapper.orderByDesc("publish_time"); // 最新的在前面

        List<TravelLog> logs = travelLogMapper.selectList(wrapper);

        // 遍历每一条游记，去用户表查头像和昵称
        for (TravelLog log : logs) {
            if (log.getUserId() != null) {
                User user = userMapper.selectById(log.getUserId());
                if (user != null) {
                    log.setUserNickname(user.getNickname());
                    log.setUserAvatar(user.getAvatar());
                } else {
                    log.setUserNickname("神秘旅友");
                    log.setUserAvatar("https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png");
                }
            }
        }
        return Result.success(logs);
    }

    // ================== 管理员接口：景点管理 (/admin/spot) ==================

    @PostMapping("/admin/spot/add")
    public Result<?> add(@RequestBody ScenicSpot spot) {
        spot.setHeatValue(0);
        spot.setStatus(1);
        scenicSpotMapper.insert(spot);
        return Result.success();
    }

    @PostMapping("/admin/spot/update")
    public Result<?> update(@RequestBody ScenicSpot spot) {
        scenicSpotMapper.updateById(spot);
        return Result.success();
    }

    @DeleteMapping("/admin/spot/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        scenicSpotMapper.deleteById(id);
        return Result.success();
    }

    // ================== 管理员接口：周边资源管理 ==================

    // --- 酒店管理 ---
    @PostMapping("/admin/hotel/add")
    public Result<?> addHotel(@RequestBody SpotHotel hotel) {
        hotelMapper.insert(hotel);
        return Result.success();
    }
    @PostMapping("/admin/hotel/update")
    public Result<?> updateHotel(@RequestBody SpotHotel hotel) {
        hotelMapper.updateById(hotel);
        return Result.success();
    }
    @DeleteMapping("/admin/hotel/delete/{id}")
    public Result<?> deleteHotel(@PathVariable Long id) {
        hotelMapper.deleteById(id);
        return Result.success();
    }

    // --- 美食管理 ---
    @PostMapping("/admin/food/add")
    public Result<?> addFood(@RequestBody SpotFood food) {
        foodMapper.insert(food);
        return Result.success();
    }
    @PostMapping("/admin/food/update")
    public Result<?> updateFood(@RequestBody SpotFood food) {
        foodMapper.updateById(food);
        return Result.success();
    }
    @DeleteMapping("/admin/food/delete/{id}")
    public Result<?> deleteFood(@PathVariable Long id) {
        foodMapper.deleteById(id);
        return Result.success();
    }
}