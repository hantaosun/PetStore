package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.LineItem;
import com.petstore.vo.OrderItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单明细 Mapper
 *
 * 注意：lineitem 表为复合主键 (orderid, linenum)，LineItem 实体未标注 @TableId。
 * 禁止调用 BaseMapper 的 selectById/updateById/deleteById 等单主键方法。
 * 所有数据库操作必须使用自定义方法。
 */
@Mapper
public interface LineItemMapper extends BaseMapper<LineItem> {

    /**
     * 查询订单下所有商品明细
     */
    List<LineItem> findByOrderid(@Param("orderid") int orderid);

    /**
     * 查询订单下所有商品明细（含商品名称、规格属性）
     */
    List<OrderItemVO> findOrderItemsByOrderid(@Param("orderid") int orderid);

    /**
     * 插入订单明细
     */
    int insertLineItem(LineItem lineItem);
}
