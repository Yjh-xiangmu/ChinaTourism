package com.tourism.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("spot_food")
public class SpotFood {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long spotId;
    private String name;
    private String coverImg;
    private BigDecimal avgCost;
    private String recommendDishes;
    private String locationDesc;
}