package shop.domain;

import java.util.List;

public interface OrderRepository {
    void add(Order order);
    List<Order> findAll();
}