import java.util.List;

public class Order {
    int id;
    User user;
    Restaurant restaurant;
    List<MenuItem> items;
    double total;
    OrderStatus status;

public Order(int id, User user, Restaurant restaurant, List<MenuItem> items, double total) {
        this.id = id;
        this.user = user;
        this.restaurant = restaurant;
        this.items = items;
        this.total = total;
        this.status = OrderStatus.ACCEPTED;
    }
}