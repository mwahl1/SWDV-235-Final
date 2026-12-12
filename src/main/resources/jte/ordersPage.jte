@import edu.cwi.data.Order
@import edu.cwi.data.User
@import java.util.List

@param String title
@param User user
@param List<Order> orders

@template.jte.orderLayout(
    title = title,
    user = @`
        <h2>${user.getFirstName()} ${user.getLastName()}</h2>
        <p>User Orders</p>
    `,
    detail = @`
        <table>
            <thead>
                <tr>
                    <th scope="col">Order</th>
                    <th scope="col">Date</th>
                    <th scope="col">Total</th>
                    <th scope="col">Details</th>
                </tr>
            </thead>
            <tbody>
                @for(Order order : orders)
                    <tr>
                        <th scope="row">${order.getId()}</th>
                        <td>${order.getOrderDate().toString()}</td>
                        <td>${String.format("$%,.2f", order.getTotalAmount())}</td>
                        <td>
                            <a href="/orders/${order.getId()}">Detail</a>
                        </td>
                    </tr>
                @endfor
            </tbody>
        </table>

        @if(orders.isEmpty())
            <p>No orders found.</p>
        @endif

        <form action="/orders" method="post">
            <button type="submit">Create Order</button>
        </form>
    `
)