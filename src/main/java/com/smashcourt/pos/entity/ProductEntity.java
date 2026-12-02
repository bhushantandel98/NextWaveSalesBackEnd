package com.smashcourt.pos.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "products")
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(255) default 'SELL'")
    private ProductSaleType saleType = ProductSaleType.SELL;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int stockQty;

    @Column(nullable = false)
    private boolean available = true;

    @Column(nullable = false)
    private String iconKey = "inventory_2";

    public UUID getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ProductCategory getCategory() { return category; }
    public void setCategory(ProductCategory category) { this.category = category; }
    public ProductSaleType getSaleType() { return saleType; }
    public void setSaleType(ProductSaleType saleType) { this.saleType = saleType; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getIconKey() { return iconKey; }
    public void setIconKey(String iconKey) { this.iconKey = iconKey; }
}
