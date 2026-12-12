package edu.cwi.data;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface OrderMapper {

    @Select("SELECT order_id as id, user_id, order_date, total_amount FROM orders WHERE user_id = #{userId}")
    List<Order> getUserOrders(int userId);

    @Select("SELECT order_id as id, user_id, order_date, total_amount FROM orders WHERE order_id = #{id}")
    Order getOrder(int id);

    @Insert("INSERT INTO orders (user_id) VALUES (#{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Update("UPDATE orders SET total_amount = #{totalAmount} WHERE order_id = #{id}")
    int updateTotal(Order order);
}