import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import java.util.Comparator;

interface IRepository<T> {
    boolean add(T item);
    boolean removeById(String id);
    T findById(String id);
    List<T> findAll();
}
abstract class Product {
    protected String id;
    protected String name;
    protected double price;

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public double getPrice() {
        return price;
    }

    public abstract double calculateFinalPrice();

    public void displayInfo() {
        System.out.println("ID: " + id + " | Name: " + name + " | Giá gốc: " + price);
    }
}

class ElectronicProduct extends Product {
    private int warrantyMonths;
    public ElectronicProduct(String id, String name, double price, int warrantyMonths) {
        super(id, name, price);
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public double calculateFinalPrice() {
        if (warrantyMonths > 12) {
            return price + 1_000_000;
        }
        return price;
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Số tháng bảo hành: " + warrantyMonths);
    }
}

class FoodProduct extends Product {
    private int discountPercent;

    public FoodProduct(String id, String name, double price, int discountPercent) {
        super(id, name, price);
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateFinalPrice() {
        return price - (price * discountPercent / 100.0);
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Giảm giá " + discountPercent + "%");
    }
}

 class ProductRepository implements IRepository<Product> {
    private List<Product> productList = new ArrayList<>();
    private Map<String, Product> productMap = new HashMap<>();

    @Override
    public boolean add(Product item) {
        if (item == null || item.getId() == null) {
            return false;
        }

        if (productMap.containsKey(item.getId())) {
            return false;
        }

        productList.add(item);
        productMap.put(item.getId(), item);
        return true;
    }

    @Override
    public boolean removeById(String id) {
        if (id == null || !productMap.containsKey(id)) {
            return false;
        }

        Product p = productMap.remove(id);
        productList.remove(p);
        return true;
    }

    @Override
    public Product findById(String id) {
        if (id == null) return null;
        return productMap.get(id);
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(productList);
    }

    public Map<String, Integer> countByType() {
        Map<String, Integer> result = new HashMap<>();

        for (Product p : productList) {
            if (p instanceof ElectronicProduct) {
                result.put("Electronic", result.getOrDefault("Electronic", 0) + 1);
            } else if (p instanceof FoodProduct) {
                result.put("Food", result.getOrDefault("Food", 0) + 1);
            }
        }
        return result;
    }
}

public class Test {
    public static void main(String[] args) {
        ProductRepository repository = new ProductRepository();

        repository.add(new ElectronicProduct("E01", "Laptop", 20000000, 24));
        repository.add(new ElectronicProduct("E02", "Headphone", 2000000, 6));
        repository.add(new FoodProduct("F01", "Milk", 30000, 10));
        repository.add(new FoodProduct("F02", "Bread", 20000, 5));

        System.out.println("===== PRODUCT LIST =====");
        List<Product> list = repository.findAll();
        for (int i = 0; i < list.size(); i++) {
            Product p = list.get(i);
            p.displayInfo();
            System.out.println("Thành tiền: " + p.calculateFinalPrice());
        }

        System.out.println("===== FIND BY ID =====");
        Product found = repository.findById("E01");
        if (found != null) {
            found.displayInfo();
            System.out.println("Thành tiền: " + found.calculateFinalPrice());
        } else {
            System.out.println("Không có sản phẩm");
        }

        System.out.println("===== SORT BY PRICE ASC =====");
        List<Product> sortedList = repository.findAll();

        Collections.sort(sortedList, new Comparator<Product>() {
            @Override
            public int compare(Product p1, Product p2) {
                if (p1.getPrice() > p2.getPrice()) {
                    return 1;
                } else if (p1.getPrice() < p2.getPrice()) {
                    return -1;
                } else {
                    return 0;
                }
            }
        });

        for (int i = 0; i < sortedList.size(); i++) {
            Product p = sortedList.get(i);
            p.displayInfo();
            System.out.println("Thành tiền: " + p.calculateFinalPrice());
        }

        System.out.println("===== STATISTICS =====");
        Map<String, Integer> stats = repository.countByType();

        for (String key : stats.keySet()) {
            System.out.println(key + ": " + stats.get(key));
        }
    }
}