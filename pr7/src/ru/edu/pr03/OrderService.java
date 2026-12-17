package ru.edu.pr03;

import java.util.Objects;

public final class OrderService {
    public Order createOrder(Employee employee) {
        return new Order(employee);
    }

    public void addProduct(Order order, Product product, int quantity) {
        Objects.requireNonNull(order, "order is null").addProduct(product, quantity);
    }

    public void confirm(Order order) {
        Objects.requireNonNull(order, "order is null").confirm();
    }

}
