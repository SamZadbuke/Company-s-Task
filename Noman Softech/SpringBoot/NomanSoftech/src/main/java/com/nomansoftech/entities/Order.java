package com.nomansoftech.entities;

import java.sql.Time;
import java.util.Date;
import java.util.List;

import jakarta.persistence.*;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_orders")
public class Order {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int orderId;

    private int userId;
    
    private int delivery_id;

    private Date orderDate;
    
    private Time OrderTime;

    private String orderStatus;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;
    
	public Order(int orderId, int userId, Date orderDate, String orderStatus, List<OrderItem> items) {
		super();
		this.orderId = orderId;
		this.userId = userId;
		this.orderDate = orderDate;
		this.orderStatus = orderStatus;
		this.items = items;
	}

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public Date getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(Date orderDate) {
		this.orderDate = orderDate;
	}

	public String getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}

	@Override
	public String toString() {
		return "CustomerOrder [orderId=" + orderId + ", userId=" + userId + ", orderDate=" + orderDate
				+ ", orderStatus=" + orderStatus + ", items=" + items + "]";
	}

    
    
}
