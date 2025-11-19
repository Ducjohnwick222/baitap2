import java.util.*;

class DuplicateIdException extends Exception {
    public DuplicateIdException(String msg) { super(msg); }
}

class InvalidPriceException extends Exception {
    public InvalidPriceException(String msg) { super(msg); }
}

class NonRefundableException extends Exception {
    public NonRefundableException(String msg) { super(msg); }
}

class NotFoundException extends Exception {
    public NotFoundException(String msg) { super(msg); }
}

interface Deliverable {
    void deliver();
}

interface Refundable {
    void refund() throws NonRefundableException;
}

interface Payment {
    void pay(Order order);
}

abstract class Product {
    protected String id;
    protected String name;
    protected double price;

    public Product(String id, String name, double price) throws InvalidPriceException {
        if (price < 0) throw new InvalidPriceException("Giá sản phẩm không hợp lệ: " + price);
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }

    @Override
    public String toString() {
        return id + " - " + name + " - " + price;
    }
}

class Book extends Product implements Deliverable, Refundable {
    private String author;

    public Book(String id, String name, double price, String author) throws InvalidPriceException {
        super(id, name, price);
        this.author = author;
    }

    @Override
    public void deliver() {
        System.out.println("Giao sách: " + name);
    }

    @Override
    public void refund() {
        System.out.println("Hoàn tiền cho sách: " + name);
    }
}

class Phone extends Product implements Deliverable, Refundable {
    private String brand;

    public Phone(String id, String name, double price, String brand) throws InvalidPriceException {
        super(id, name, price);
        this.brand = brand;
    }

    @Override
    public void deliver() {
        System.out.println("Giao điện thoại: " + name);
    }

    @Override
    public void refund() {
        System.out.println("Hoàn tiền điện thoại: " + name);
    }
}

class Laptop extends Product implements Deliverable, Refundable {
    private String brand;

    public Laptop(String id, String name, double price, String brand) throws InvalidPriceException {
        super(id, name, price);
        this.brand = brand;
    }

    @Override
    public void deliver() {
        System.out.println("Giao laptop: " + name);
    }

    @Override
    public void refund() throws NonRefundableException {
        throw new NonRefundableException("Laptop không hỗ trợ hoàn tiền!");
    }
}

class Customer {
    String id;
    String name;

    public Customer(String id, String name) {
        this.id = id;
        this.name = name;
    }
}

class Order {
    String id;
    Customer customer;
    Product product;

    public Order(String id, Customer customer, Product product) {
        this.id = id;
        this.customer = customer;
        this.product = product;
    }

    public double getTotal() {
        return product.price;
    }
}

class CreditCardPayment implements Payment {
    public void pay(Order order) {
        System.out.println("Thanh toán qua Credit Card: " + order.getTotal());
    }
}

class PaypalPayment implements Payment {
    public void pay(Order order) {
        System.out.println("Thanh toán qua PayPal: " + order.getTotal());
    }
}

class CashPayment implements Payment {
    public void pay(Order order) {
        System.out.println("Thanh toán tiền mặt: " + order.getTotal());
    }
}

class MoMoPayment implements Payment {
    public void pay(Order order) {
        System.out.println("Thanh toán MoMo: " + order.getTotal());
    }
}

interface IdExtractor<T> {
    String getId(T item);
}

class Repository<T> {
    Map<String, T> data = new HashMap<>();
    IdExtractor<T> extractor;

    public Repository(IdExtractor<T> extractor) {
        this.extractor = extractor;
    }

    public void add(T item) throws DuplicateIdException {
        String id = extractor.getId(item);
        if (data.containsKey(id)) throw new DuplicateIdException("ID đã tồn tại: " + id);
        data.put(id, item);
    }

    public void update(T item) throws NotFoundException {
        String id = extractor.getId(item);
        if (!data.containsKey(id)) throw new NotFoundException("Không tìm thấy ID: " + id);
        data.put(id, item);
    }

    public void delete(String id) throws NotFoundException {
        if (!data.containsKey(id)) throw new NotFoundException("Không tìm thấy ID: " + id);
        data.remove(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(data.values());
    }
}

class ProductRepository extends Repository<Product> {
    public ProductRepository() {
        super(p -> p.getId());
    }
}

class CustomerRepository extends Repository<Customer> {
    public CustomerRepository() {
        super(c -> c.id);
    }
}

class OrderRepository extends Repository<Order> {
    public OrderRepository() {
        super(o -> o.id);
    }
}

public class baitap2 {
    public static void main(String[] args) {
        try {
            ProductRepository productRepo = new ProductRepository();
            CustomerRepository customerRepo = new CustomerRepository();
            OrderRepository orderRepo = new OrderRepository();

            Product b1 = new Book("p1", "Lập trình Java", 100, "Nguyễn A");
            Product p1 = new Phone("p2", "iPhone 14", 25000, "Apple");
            Product l1 = new Laptop("p3", "Dell XPS", 35000, "Dell");

            productRepo.add(b1);
            productRepo.add(p1);
            productRepo.add(l1);

            try {
                productRepo.add(b1);
            } catch (DuplicateIdException e) {
                System.out.println("Lỗi: " + e.getMessage());
            }

            System.out.println("\nDanh sách sản phẩm:");
            for (Product p : productRepo.findAll()) System.out.println(p);

            Customer c1 = new Customer("c1", "Trần Văn B");
            customerRepo.add(c1);

            Order o1 = new Order("o1", c1, p1);
            orderRepo.add(o1);

            System.out.println("\nGiao hàng & hoàn tiền:");
            ((Deliverable) p1).deliver();
            ((Deliverable) l1).deliver();

            try {
                ((Refundable) l1).refund();
            } catch (NonRefundableException e) {
                System.out.println("Lỗi hoàn tiền: " + e.getMessage());
            }

            System.out.println("\nThanh toán:");
            new CreditCardPayment().pay(o1);
            new PaypalPayment().pay(o1);
            new CashPayment().pay(o1);
            new MoMoPayment().pay(o1);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
