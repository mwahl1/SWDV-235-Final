package edu.cwi;

import java.util.List;

import io.javalin.Javalin;
import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.post;
import static io.javalin.apibuilder.ApiBuilder.delete;
import static io.javalin.apibuilder.ApiBuilder.path;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;

public class Main {
    public static void main(String[] args) {
        Javalin.create(config -> {
            config.fileRenderer(new JavalinJte());
            config.staticFiles.add("/public", Location.CLASSPATH);

            config.routes.beforeMatched(ctx -> {
                if (ctx.routeRoles().isEmpty()) {
                    return;
                }

                String role = ctx.cookieStore().get("user-role");

                if (role == null) {
                    ctx.redirect("/unauthorized.html");
                    return;
                }

                AppRole appRole = AppRole.valueOf(role);

                if (!ctx.routeRoles().contains(appRole)) {
                    ctx.redirect("/unauthorized.html");
                }
            });

            UsersController usersController = new UsersController();
            OrdersController ordersController = new OrdersController();

            config.routes.post("/register", usersController::create);
            config.routes.post("/login", usersController::authenticateUser);
            config.routes.get("/logout", usersController::logout);

            config.routes.apiBuilder(() -> {
                path("/orders", List.of(AppRole.CUSTOMER), () -> {
                    get(ordersController::getOrders);
                    post(ordersController::createOrder);

                    get("/{id}", ctx -> ordersController.getOrder(
                        ctx, ctx.pathParam("id")));

                    post("/{id}/items", ordersController::createOrderItem);

                    delete("/items/{id}", ctx -> ordersController.deleteOrderItem(
                        ctx, ctx.pathParam("id")));
                });
            });
        }).start(7070);
    }
}