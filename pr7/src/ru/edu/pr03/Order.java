package ru.edu.pr03;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public final class Order {
    private final Employee employee;
    private final List<OrderItem> items = new ArrayList<>();
    private final List<String> history = new ArrayList<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Employee employee) {
        this.employee = Objects.requireNonNull(employee, "employee is null");
    }

    public void addProduct(Product product, int quantity) {
        ensureDraft();
        if (product == null) {
            throw new IllegalArgumentException("product is null");
        }
        for (OrderItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.increase(quantity);
                history.add("add " + product.getId() + " x" + quantity);
                return;
            }
        }
        items.add(new OrderItem(product, quantity));
        history.add("add " + product.getId() + " x" + quantity);
    }

    public void removeProduct(String productId) {
        ensureDraft();
        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            OrderItem item = iterator.next();
            if (item.getProduct().getId().equals(productId)) {
                iterator.remove();
                history.add("remove " + productId);
                return;
            }
        }
    }

    public double total() {
        double sum = 0;
        for (OrderItem item : items) {
            sum += item.getLineTotal();
        }
        return sum;
    }

    public void confirm() {
        ensureDraft();
        if (items.isEmpty()) {
            throw new IllegalStateException("order is empty");
        }
        status = OrderStatus.CONFIRMED;
        history.add("confirm");
    }

    private void ensureDraft() {
        if (status == OrderStatus.CONFIRMED) {
            throw new IllegalStateException("order is confirmed");
        }
    }

    public List<String> getHistory() { return List.copyOf(history); }
    public int addHistorySize(Order order) {
        return Objects.requireNonNull(order, "order is null").getHistory().size();
    }
    public List<OrderItem> getItems() { return List.copyOf(items); }
    public OrderStatus getStatus() { return status; }
    public Employee getEmployee() { return employee; }
}
