package com.tourism.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tourism.common.Result;
import com.tourism.entity.ScenicSpot;
import com.tourism.mapper.ScenicSpotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ScenicSpotService {

    @Autowired
    private ScenicSpotMapper scenicSpotMapper;

    // 搜索/筛选列表
    public Result<List<ScenicSpot>> getList(String city, String category, String keyword) {
        QueryWrapper<ScenicSpot> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 1. 基础条件：只查上架的

        // 2. 城市筛选 (保留原逻辑：如果前端明确传了特定city，依然生效)
        if (StringUtils.hasText(city) && !"全部".equals(city)) {
            wrapper.eq("city", city);
        }

        // 3. 分类筛选 (保留原逻辑)
        if (StringUtils.hasText(category) && !"全部".equals(category)) {
            wrapper.eq("category", category);
        }

        // 4. 关键词搜索 (升级：同时搜 名称 OR 城市 OR 省份 OR 区域)
        // 这里的逻辑是：(name like %k% OR city like %k% OR province like %k% OR district like %k%)
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like("name", keyword)      // 匹配景点名
                    .or()
                    .like("city", keyword)      // 匹配城市 (如：北京)
                    .or()
                    .like("province", keyword)  // 匹配省份 (如：陕西)
                    .or()
                    .like("district", keyword)  // 匹配行政区 (如：朝阳区)
            );
        }

        // 按热度降序排列
        wrapper.orderByDesc("heat_value");

        List<ScenicSpot> list = scenicSpotMapper.selectList(wrapper);
        return Result.success(list);
    }

    // 获取详情 (保持不变)
    public Result<ScenicSpot> getDetail(Long id) {
        ScenicSpot spot = scenicSpotMapper.selectById(id);
        if (spot == null) {
            return Result.error("景点不存在");
        }
        return Result.success(spot);
    }
}