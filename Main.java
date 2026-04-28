import java.util.*;
import java.util.concurrent.*;

public class Main {

    static List<Restaurant> restaurants = new ArrayList<>();
    static List<DeliveryAgent> agents = new ArrayList<>();
    static Map<Integer, Order> orders = new HashMap<>();

    // increased thread pool for more parallel orders
    static ExecutorService executor =
            Executors.newFixedThreadPool(10);

    static int orderId = 1;

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        loadData();

        System.out.println("===== FOOD DELIVERY APP =====");

        System.out.print("Enter Username: ");
        String name = sc.nextLine();

        System.out.print("Enter Location: ");
        String location = sc.nextLine();

        User user = new User(1, name, location);

        while (true) {

            System.out.println("\n1.Place Order");
            System.out.println("2.Track Orders");
            System.out.println("3.Exit");

            System.out.print("Choose: ");
            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    placeOrder(sc, user);
                    break;

                case 2:
                    trackOrders();
                    break;

                case 3:
                    executor.shutdown();
                    System.exit(0);
            }
        }
    }

    static void loadData() {

        Restaurant r1 = new Restaurant(1, "A2B");
        r1.addItem(new MenuItem(1, "Dosa", 80, 3));
        r1.addItem(new MenuItem(2, "Idly", 40, 2));

        Restaurant r2 = new Restaurant(2, "Pizza Hut");
        r2.addItem(new MenuItem(1, "Veg Pizza", 200, 2));
        r2.addItem(new MenuItem(2, "Garlic Bread", 120, 3));

        Restaurant r3 = new Restaurant(3, "KFC");
        r3.addItem(new MenuItem(1, "Chicken Bucket", 350, 3));
        r3.addItem(new MenuItem(2, "Burger", 180, 4));

        restaurants.add(r1);
        restaurants.add(r2);
        restaurants.add(r3);

        // more agents added
        agents.add(new DeliveryAgent(1, "Ravi"));
        agents.add(new DeliveryAgent(2, "Kumar"));
        agents.add(new DeliveryAgent(3, "Arun"));
        agents.add(new DeliveryAgent(4, "Vijay"));
    }

    static void placeOrder(Scanner sc, User user) {

        System.out.println("\nChoose Restaurant:");

        for (Restaurant r : restaurants) {
            System.out.println(r.id + ". " + r.name);
        }

        int rid = sc.nextInt();

        Restaurant selected = restaurants.get(rid - 1);

        System.out.println("\nMenu:");

        for (MenuItem m : selected.menu) {
            System.out.println(m.id + ". " + m.name + " ₹" + m.price + " | Prep Time: " + m.prepTime + " mins");
        }

        List<MenuItem> items = new ArrayList<>();
        double total = 0;

        while (true) {

            System.out.print("Enter Item Id (0 to stop): ");
            int itemId = sc.nextInt();

            if (itemId == 0)
                break;

            MenuItem item = selected.menu.get(itemId - 1);

            items.add(item);
            total += item.price;
        }

        Order order = new Order(orderId++, user,
                selected, items, total);

        orders.put(order.id, order);

        System.out.println("Order Placed Successfully");
        System.out.println("Total = ₹" + total);

        executor.submit(() -> processOrder(order));
    }

    static void processOrder(Order order) {

        try {

            update(order, OrderStatus.ACCEPTED);

            update(order, OrderStatus.PREPARING);

            int prep = 1;

            for (MenuItem item : order.items) {
                prep += item.prepTime;
            }

            Thread.sleep(prep * 1000);

            update(order, OrderStatus.READY);

            DeliveryAgent agent = assignAgent();

            if (agent == null) {
                System.out.println("No Agent Available For Order " + order.id);
                return;
            }

            update(order, OrderStatus.OUT_FOR_DELIVERY);

            System.out.println("Agent " + agent.name +
                    " picked Order " + order.id +
                    " from " + order.restaurant.name);

            Thread.sleep(4000);

            update(order, OrderStatus.DELIVERED);

            agent.available = true;

            System.out.println("Agent " + agent.name +
                    " is Available Now");

        } catch (Exception e) {
        }
    }

    static synchronized DeliveryAgent assignAgent() {

        for (DeliveryAgent a : agents) {

            if (a.available) {
                a.available = false;
                return a;
            }
        }

        return null;
    }

    static void update(Order order, OrderStatus status)
            throws Exception {

        order.status = status;

        System.out.println("Order " + order.id +
                " -> " + status);

        Thread.sleep(5000);
    }

    static void trackOrders() {

        for (Order o : orders.values()) {

            System.out.println("Order ID: " + o.id +
                    " | Hotel: " + o.restaurant.name +
                    " | Status: " + o.status);
        }

        System.out.println("\nAgents Status:");

        for (DeliveryAgent a : agents) {
            System.out.println(a.name + " -> " +
                    (a.available ? "Available" : "Busy"));
        }
    }
}