package com.tourism.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("spot_hotel")
public class SpotHotel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long spotId;
    private String name;
    private String coverImg;
    private BigDecimal price;
    private String distanceDesc;
    private String contactInfo;
}