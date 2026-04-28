import java.util.*;

public class Restaurant {
    int id;
    String name;
    ArrayList<MenuItem> menu = new ArrayList<>();

    Restaurant(int id, String name) {
        this.id = id;
        this.name = name;
    }

    void addItem(MenuItem item) {
        menu.add(item);
    }
}
