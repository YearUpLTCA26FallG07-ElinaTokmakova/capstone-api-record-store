package org.yearup.models.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "order_line_items")
public class OrderLineItem {

    @Id
    @Column(name = "order_id", nullable = false)
    private int orderId;

    @Column(name = "order_line_item_id", nullable = false)
    private int orderLineItemId;

    @Column(name = "product_id", nullable = false)
    private int productId;

    @Column(name = "sales_price", nullable = false)
    private BigDecimal salesPrice;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "discount")
    private BigDecimal discount;

    public OrderLineItem() {
    }

    public OrderLineItem(int orderId, int orderLineItemId, int productId, BigDecimal salesPrice, int quantity, BigDecimal discount) {
        this.orderId = orderId;
        this.orderLineItemId = orderLineItemId;
        this.productId = productId;
        this.salesPrice = salesPrice;
        this.quantity = quantity;
        this.discount = discount;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getOrderLineItemId() {
        return orderLineItemId;
    }

    public void setOrderLineItemId(int orderLineItemId) {
        this.orderLineItemId = orderLineItemId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public BigDecimal getSalesPrice() {
        return salesPrice;
    }

    public void setSalesPrice(BigDecimal salesPrice) {
        this.salesPrice = salesPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }
}
