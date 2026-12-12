package edu.cwi;

import org.apache.ibatis.session.SqlSession;
import org.mindrot.jbcrypt.BCrypt;

import edu.cwi.data.MyBatisConfiguration;
import edu.cwi.data.User;
import edu.cwi.data.UserMapper;

import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;

public class UsersController {

    public void create(Context ctx) {
        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            User user = ctx.bodyAsClass(User.class);

            String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
            user.setPassword(hashedPassword);
            user.setRole("CUSTOMER");

            mapper.insert(user);
            session.commit();

            ctx.cookieStore().set("user-id", user.getId());
            ctx.cookieStore().set("user-role", user.getRole());

            ctx.redirect("/orders");
        }
    }

    public void authenticateUser(Context ctx) {
        String username = ctx.formParam("username");
        String password = ctx.formParam("password");

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            User user = mapper.getByUsername(username);

            if (user != null && password != null) {
                if (BCrypt.checkpw(password, user.getPassword())) {
                    ctx.cookieStore().set("user-id", user.getId());
                    ctx.cookieStore().set("user-role", user.getRole());
                    ctx.redirect("/orders");
                    return;
                }
            }

            ctx.cookieStore().clear();
            throw new UnauthorizedResponse();
        }
    }

    public void logout(Context ctx) {
        ctx.cookieStore().clear();
        ctx.redirect("/");
    }
}