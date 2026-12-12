package edu.cwi;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.SqlSession;

import edu.cwi.data.MyBatisConfiguration;
import edu.cwi.data.Order;
import edu.cwi.data.OrderItem;
import edu.cwi.data.OrderItemMapper;
import edu.cwi.data.OrderMapper;
import edu.cwi.data.User;
import edu.cwi.data.UserMapper;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.UnauthorizedResponse;

public class OrdersController {

    public void getOrders(Context ctx) {
        Integer userId = ctx.cookieStore().get("user-id");

        if (userId == null) {
            throw new UnauthorizedResponse();
        }

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            UserMapper userMapper = session.getMapper(UserMapper.class);
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            User user = userMapper.getById(userId);
            List<Order> orders = orderMapper.getUserOrders(userId);

            ctx.render("jte/ordersPage.jte", Map.of(
                "title", "Orders",
                "user", user,
                "orders", orders
            ));
        }
    }

    public void createOrder(Context ctx) {
        Integer userId = ctx.cookieStore().get("user-id");

        if (userId == null) {
            throw new UnauthorizedResponse();
        }

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            UserMapper userMapper = session.getMapper(UserMapper.class);
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            User user = userMapper.getById(userId);

            if (user == null) {
                throw new UnauthorizedResponse();
            }

            Order order = new Order();
            order.setUserId(userId);

            orderMapper.insert(order);
            session.commit();

            ctx.redirect("/orders/" + order.getId());
        }
    }

    public void getOrder(Context ctx, String resourceId) {
        Integer userId = ctx.cookieStore().get("user-id");

        if (userId == null) {
            throw new UnauthorizedResponse();
        }

        int orderId = Integer.parseInt(resourceId);

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            UserMapper userMapper = session.getMapper(UserMapper.class);
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);
            OrderItemMapper orderItemMapper = session.getMapper(OrderItemMapper.class);

            User user = userMapper.getById(userId);
            Order order = orderMapper.getOrder(orderId);

            if (order == null) {
                ctx.status(404).result("Order not found");
                return;
            }

            if (order.getUserId() != userId) {
                throw new UnauthorizedResponse();
            }

            List<OrderItem> orderItems = orderItemMapper.getOrderItems(orderId);

            ctx.render("jte/orderDetail.jte", Map.of(
                "title", "Order Details",
                "user", user,
                "order", order,
                "orderItems", orderItems
            ));
        }
    }

    public void createOrderItem(Context ctx) {
        Integer userId = ctx.cookieStore().get("user-id");

        if (userId == null) {
            throw new UnauthorizedResponse();
        }

        int orderId = Integer.parseInt(ctx.pathParam("id"));

        String itemName = ctx.formParam("itemName");
        String itemDescription = ctx.formParam("itemDescription");
        String itemPriceValue = ctx.formParam("itemPrice");
        String quantityValue = ctx.formParam("quantity");

        if (itemName == null || itemName.isBlank()
                || itemPriceValue == null || quantityValue == null) {
            ctx.status(400).result("Missing item information");
            return;
        }

        BigDecimal itemPrice;
        int quantity;

        try {
            itemPrice = new BigDecimal(itemPriceValue);
            quantity = Integer.parseInt(quantityValue);
        } catch (IllegalArgumentException ex) {
            ctx.status(400).result("Invalid item information");
            return;
        }

        if (itemPrice.compareTo(BigDecimal.ZERO) <= 0
                || itemPrice.scale() > 2 || quantity <= 0) {
            ctx.status(400).result("Invalid price or quantity");
            return;
        }

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);
            OrderItemMapper orderItemMapper = session.getMapper(OrderItemMapper.class);

            Order order = orderMapper.getOrder(orderId);

            if (order == null) {
                ctx.status(404).result("Order not found");
                return;
            }

            if (order.getUserId() != userId) {
                throw new UnauthorizedResponse();
            }

            BigDecimal total = itemPrice.multiply(BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setItemName(itemName);
            orderItem.setItemDescription(itemDescription);
            orderItem.setItemPrice(itemPrice);
            orderItem.setQuantity(quantity);
            orderItem.setTotal(total);

            orderItemMapper.insert(orderItem);

            order.setTotalAmount(order.getTotalAmount().add(total));
            orderMapper.updateTotal(order);

            session.commit();

            ctx.redirect("/orders/" + orderId);
        }
    }

    public void deleteOrderItem(Context ctx, String resourceId) {
        Integer userId = ctx.cookieStore().get("user-id");

        if (userId == null) {
            throw new UnauthorizedResponse();
        }

        int orderItemId = Integer.parseInt(resourceId);

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);
            OrderItemMapper orderItemMapper = session.getMapper(OrderItemMapper.class);

            OrderItem orderItem = orderItemMapper.getById(orderItemId);

            if (orderItem == null) {
                ctx.status(404).result("Order item not found");
                return;
            }

            Order order = orderMapper.getOrder(orderItem.getOrderId());

            if (order == null) {
                ctx.status(404).result("Order not found");
                return;
            }

            if (order.getUserId() != userId) {
                throw new UnauthorizedResponse();
            }

            orderItemMapper.delete(orderItemId);

            order.setTotalAmount(
                order.getTotalAmount().subtract(orderItem.getTotal())
            );

            orderMapper.updateTotal(order);

            session.commit();

            ctx.redirect("/orders/" + order.getId(), HttpStatus.SEE_OTHER);
        }
    }
}