package edu.cwi.data;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

public interface OrderItemMapper {

    @Select("SELECT order_item_id as id, order_id, item_name, item_description, item_price, quantity, total, created_at FROM order_items WHERE order_id = #{orderId}")
    List<OrderItem> getOrderItems(int orderId);

    @Select("SELECT order_item_id as id, order_id, item_name, item_description, item_price, quantity, total, created_at FROM order_items WHERE order_item_id = #{id}")
    OrderItem getById(int id);

    @Insert("INSERT INTO order_items (order_id, item_name, item_description, item_price, quantity, total) VALUES (#{orderId}, #{itemName}, #{itemDescription}, #{itemPrice}, #{quantity}, #{total})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderItem orderItem);

    @Delete("DELETE FROM order_items WHERE order_item_id = #{id}")
    int delete(int id);
}