package com.flashsalex.inventory.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    @Id
    private UUID productId;

    @Column(nullable = false)
    private int initialStock;

    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected InventoryItem() {}

    public InventoryItem(UUID productId, int initialStock) {
        this.productId = productId;
        this.initialStock = initialStock;
        this.updatedAt = Instant.now();
    }

    public UUID getProductId() { return productId; }
    public int getInitialStock() { return initialStock; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }

    public void changeInitialStock(int initialStock) {
        this.initialStock = initialStock;
        this.updatedAt = Instant.now();
    }
}
