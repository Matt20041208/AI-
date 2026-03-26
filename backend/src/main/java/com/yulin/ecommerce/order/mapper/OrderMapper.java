package com.yulin.ecommerce.order.mapper;

import com.yulin.ecommerce.order.entity.Order;
import com.yulin.ecommerce.order.entity.OrderItem;

import java.util.List;
import java.math.BigDecimal;

public interface OrderMapper {
    // 插入订单
    int insertOrder(Order order);
    
    // 插入订单项
    int insertOrderItem(OrderItem orderItem);
    
    // 根据用户ID查询订单
    List<Order> getOrdersByUserId(Long userId);
    
    // 根据ID查询订单
    Order getOrderById(Long id);
    
    // 根据订单ID查询订单项
    List<OrderItem> getOrderItemsByOrderId(Long orderId);
    
    // 更新订单状态
    int updateOrderStatus(java.util.Map<String, Object> params);
    
    // 删除订单
    int deleteOrder(Long id);
    
    // 查询所有订单
    List<Order> getAllOrders();
    
    // 获取总销售额
    BigDecimal getTotalSales();
    
    // 获取总订单数
    Integer getTotalOrders();
    
    // 获取总商品数
    Integer getTotalProducts();
    
    // 获取销量前N的商品
    List<Object[]> getTopSellingProducts(int limit);
}