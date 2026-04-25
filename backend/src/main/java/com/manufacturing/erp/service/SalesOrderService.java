package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.SalesOrder;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SalesOrderService {

    @Autowired
    private DataStore dataStore;

    public List<SalesOrder> getAllOrders() {
        return new ArrayList<>(dataStore.getSalesOrders().values());
    }

    public SalesOrder getOrderById(String id) {
        return dataStore.getSalesOrders().get(id);
    }

    public SalesOrder createOrder(SalesOrder order) {
        String id = "SO" + String.format("%06d", dataStore.nextSalesOrderId());
        order.setId(id);
        order.setOrderNo("SO" + LocalDateTime.now().toString().replace("-", "").replace(":", "").replace("T", "").substring(0, 12));
        order.setStatus("DRAFT");
        order.setOrderDate(LocalDateTime.now());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getSalesOrders().put(id, order);
        return order;
    }

    public SalesOrder confirmOrder(String id) {
        SalesOrder order = dataStore.getSalesOrders().get(id);
        if (order == null) {
            return null;
        }
        if (!"DRAFT".equals(order.getStatus())) {
            throw new RuntimeException("只有草稿状态的订单才能确认");
        }
        order.setStatus("CONFIRMED");
        order.setUpdatedAt(LocalDateTime.now());
        return order;
    }

    public SalesOrder updateOrder(String id, SalesOrder order) {
        SalesOrder existing = dataStore.getSalesOrders().get(id);
        if (existing == null) {
            return null;
        }
        if (!"DRAFT".equals(existing.getStatus())) {
            throw new RuntimeException("只有草稿状态的订单才能修改");
        }
        existing.setCustomerName(order.getCustomerName());
        existing.setItems(order.getItems());
        existing.setDeliveryDate(order.getDeliveryDate());
        existing.setUpdatedAt(LocalDateTime.now());
        return existing;
    }

    public boolean deleteOrder(String id) {
        SalesOrder order = dataStore.getSalesOrders().get(id);
        if (order == null) {
            return false;
        }
        if (!"DRAFT".equals(order.getStatus())) {
            throw new RuntimeException("只有草稿状态的订单才能删除");
        }
        return dataStore.getSalesOrders().remove(id) != null;
    }
}
