package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.StockNotification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface StockNotificationMapper extends BaseMapper<StockNotification> {

    @Select("SELECT * FROM stock_notification WHERE itemid = #{itemid} AND notified = 0")
    List<StockNotification> findPendingByItemId(@Param("itemid") String itemid);

    @Update("UPDATE stock_notification SET notified = 1 WHERE itemid = #{itemid} AND notified = 0")
    int markNotified(@Param("itemid") String itemid);
}
