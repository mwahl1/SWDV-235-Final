@import edu.cwi.data.User
@import edu.cwi.data.Order
@import edu.cwi.data.OrderItem
@import java.util.List

@param String title
@param User user
@param Order order
@param List<OrderItem> orderItems

@template.jte.orderLayout(
    title = title,
    user = @`
        <h2>${user.getFirstName()} ${user.getLastName()}</h2>
        <p>Order #${order.getId()}</p>
        <p>Total: ${String.format("$%,.2f", order.getTotalAmount())}</p>
        <a href="/orders">Back to Orders</a>
    `,
    detail = @`
        <h2>Order Items</h2>

        <table>
            <thead>
                <tr>
                    <th>Item</th>
                    <th>Description</th>
                    <th>Price</th>
                    <th>Quantity</th>
                    <th>Total</th>
                    <th>Delete</th>
                </tr>
            </thead>
            <tbody>
                @for(OrderItem item : orderItems)
                    <tr>
                        <td>${item.getItemName()}</td>
                        <td>${item.getItemDescription()}</td>
                        <td>${String.format("$%,.2f", item.getItemPrice())}</td>
                        <td>${item.getQuantity()}</td>
                        <td>${String.format("$%,.2f", item.getTotal())}</td>
                        <td>
                            <button type="button" onclick="deleteItem(this.dataset.id)" data-id="${item.getId()}">
                                Delete
                            </button>
                        </td>
                    </tr>
                @endfor
            </tbody>
        </table>

        @if(orderItems.isEmpty())
            <p>No order items found.</p>
        @endif

        <h2>Add Order Item</h2>

        <form action="/orders/${order.getId()}/items" method="post">
            <label>Item Name:</label>
            <input type="text" name="itemName" required>

            <label>Description:</label>
            <input type="text" name="itemDescription">

            <label>Price:</label>
            <input type="number" name="itemPrice" min="0.01" step="0.01" required>

            <label>Quantity:</label>
            <input type="number" name="quantity" min="1" value="1" required>

            <button type="submit">Add Item</button>
        </form>

        <script>
            async function deleteItem(id) {
                const response = await fetch("/orders/items/" + id, {
                    method: "DELETE"
                });

                if (response.ok) {
                    window.location.reload();
                } else {
                    alert("Unable to delete item");
                }
            }
        </script>
    `
)