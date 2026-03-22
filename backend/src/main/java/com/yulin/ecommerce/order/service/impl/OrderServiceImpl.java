package com.yulin.ecommerce.order.service.impl;

import com.yulin.ecommerce.order.entity.Order;
import com.yulin.ecommerce.order.entity.OrderItem;
import com.yulin.ecommerce.order.service.OrderService;
import com.yulin.ecommerce.order.mapper.OrderMapper;
import com.yulin.ecommerce.cart.entity.Cart;
import com.yulin.ecommerce.cart.entity.CartItem;
import com.yulin.ecommerce.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Override
    @Transactional
    public Order createOrderFromCart(Long userId, Cart cart, String orderType) {
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("购物车为空，无法创建订单");
        }
        
        Order order = new Order(userId, cart.getTotalPrice(), orderType);
        order.setCreateTime(new Date());
        order.setStatus("待付款");
        
        // 插入订单
        orderMapper.insertOrder(order);
        
        // 将购物车项转换为订单项
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem(
                    cartItem.getProductId(),
                    cartItem.getProductName(),
                    cartItem.getProductImage(),
                    cartItem.getProductPrice(),
                    cartItem.getQuantity()
            );
            orderItem.setOrderId(order.getId());
            orderItem.setTotalPrice(cartItem.getProductPrice().multiply(new BigDecimal(cartItem.getQuantity())));
            orderItems.add(orderItem);
            
            // 插入订单项
            orderMapper.insertOrderItem(orderItem);
            
            // 更新商品库存和销量
            productService.updateStock(cartItem.getProductId(), -cartItem.getQuantity());
            productService.updateSales(cartItem.getProductId(), cartItem.getQuantity());
        }
        
        order.setItems(orderItems);
        return order;
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        List<Order> orders = orderMapper.getOrdersByUserId(userId);
        // 为每个订单加载订单项
        for (Order order : orders) {
            List<OrderItem> items = orderMapper.getOrderItemsByOrderId(order.getId());
            order.setItems(items);
        }
        return orders;
    }

    @Override
    public org.springframework.data.domain.Page<Order> getOrdersByUserId(Long userId, Integer page, Integer pageSize) {
        // 获取用户的所有订单
        List<Order> userOrders = getOrdersByUserId(userId);
        
        // 处理分页参数
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        // 计算总页数
        int totalItems = userOrders.size();
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        
        // 计算起始和结束索引
        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalItems);
        
        // 获取当前页的订单
        List<Order> paginatedOrders = new ArrayList<>();
        if (startIndex < totalItems) {
            paginatedOrders = userOrders.subList(startIndex, endIndex);
        }
        
        // 创建Page对象
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page - 1, pageSize);
        return new org.springframework.data.domain.PageImpl<>(paginatedOrders, pageable, totalItems);
    }
    
    @Override
    public Order getOrderById(Long id) {
        Order order = orderMapper.getOrderById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        // 加载订单项
        List<OrderItem> items = orderMapper.getOrderItemsByOrderId(order.getId());
        order.setItems(items);
        return order;
    }
    
    @Override
    @Transactional
    public Order payOrder(Long id) {
        Order order = getOrderById(id);
        if ("已付款".equals(order.getStatus())) {
            throw new RuntimeException("订单已付款，无需重复付款");
        }
        
        // 更新订单状态
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);
        params.put("status", "已付款");
        orderMapper.updateOrderStatus(params);
        
        // 重新查询订单
        return getOrderById(id);
    }
    
    @Override
    @Transactional
    public void deleteOrder(Long id) {
        // 直接删除订单，不检查订单是否存在
        orderMapper.deleteOrder(id);
    }

    @Override
    public List<Order> getAllOrders() {
        List<Order> orders = orderMapper.getAllOrders();
        // 为每个订单加载订单项
        for (Order order : orders) {
            List<OrderItem> items = orderMapper.getOrderItemsByOrderId(order.getId());
            order.setItems(items);
        }
        return orders;
    }

    @Override
    public double getTotalSales() {
        BigDecimal totalSales = orderMapper.getTotalSales();
        return totalSales != null ? totalSales.doubleValue() : 0.0;
    }

    @Override
    public int getTotalOrders() {
        Integer totalOrders = orderMapper.getTotalOrders();
        return totalOrders != null ? totalOrders : 0;
    }

    @Override
    public int getTotalProducts() {
        Integer totalProducts = orderMapper.getTotalProducts();
        return totalProducts != null ? totalProducts : 0;
    }

    @Override
    public List<Object[]> getTopSellingProducts(int limit) {
        return orderMapper.getTopSellingProducts(limit);
    }
}