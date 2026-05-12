package com.amarie.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Furniture {
    private int furnitureId;
    private String itemName;
    private String category;
    private String material;
    private String color;
    private String roomType;
    private BigDecimal price;
    private BigDecimal weightLbs;
    private boolean assembled;
    private int inStockQty;
    private int reorderLevel;
    private Timestamp createdAt;

    public Furniture() {}

    public Furniture(String itemName, String category, String material, String color, String roomType,
                     BigDecimal price, BigDecimal weightLbs, boolean assembled, int inStockQty, int reorderLevel) {
        this.itemName = itemName;
        this.category = category;
        this.material = material;
        this.color = color;
        this.roomType = roomType;
        this.price = price;
        this.weightLbs = weightLbs;
        this.assembled = assembled;
        this.inStockQty = inStockQty;
        this.reorderLevel = reorderLevel;
    }

    // ---------- Debug/testing helpers ----------
    /** Trims text fields and applies safe defaults for null numeric values. */
    public void normalize() {
        if (itemName != null) itemName = itemName.trim();
        if (category != null) category = category.trim();
        if (material != null) material = material.trim();
        if (color != null) color = color.trim();
        if (roomType != null) roomType = roomType.trim();

        if (price == null) price = BigDecimal.ZERO;
        if (weightLbs == null) weightLbs = BigDecimal.ZERO;

        // Defensive defaults
        if (inStockQty < 0) inStockQty = 0;
        if (reorderLevel < 0) reorderLevel = 0;
    }

    /**
     * Validates data before INSERT/UPDATE. Throwing IllegalArgumentException is ideal
     * because your GUI can show the message directly in a popup.
     */
    public void validateForSave(boolean requireId) {
        normalize();

        if (requireId && furnitureId <= 0) {
            throw new IllegalArgumentException("Select a record first (ID is missing).");
        }

        // Required fields (match your DB NOT NULL rules)
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item Name is required.");
        }
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("Color is required.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("Material is required.");
        }
        if (roomType == null || roomType.isBlank()) {
            throw new IllegalArgumentException("Room Type is required.");
        }

        // Length checks (match DB column sizes)
        if (itemName.length() > 80) {
            throw new IllegalArgumentException("Item Name must be 80 characters or less.");
        }
        if (color.length() > 30) {
            throw new IllegalArgumentException("Color must be 30 characters or less.");
        }

        // Numeric checks (match your constraints / real-world rules)
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (weightLbs.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Weight cannot be negative.");
        }
        if (inStockQty < 0) {
            throw new IllegalArgumentException("In Stock Qty cannot be negative.");
        }
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder Level cannot be negative.");
        }
    }

    /** Optional helper for debugging to compare objects safely. */
    public Furniture copy() {
        Furniture c = new Furniture();
        c.furnitureId = this.furnitureId;
        c.itemName = this.itemName;
        c.category = this.category;
        c.material = this.material;
        c.color = this.color;
        c.roomType = this.roomType;
        c.price = this.price;
        c.weightLbs = this.weightLbs;
        c.assembled = this.assembled;
        c.inStockQty = this.inStockQty;
        c.reorderLevel = this.reorderLevel;
        c.createdAt = this.createdAt;
        return c;
    }

    // ---------- Getters/Setters ----------
    public int getFurnitureId() { return furnitureId; }
    public void setFurnitureId(int furnitureId) { this.furnitureId = furnitureId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getWeightLbs() { return weightLbs; }
    public void setWeightLbs(BigDecimal weightLbs) { this.weightLbs = weightLbs; }

    public boolean isAssembled() { return assembled; }
    public void setAssembled(boolean assembled) { this.assembled = assembled; }

    public int getInStockQty() { return inStockQty; }
    public void setInStockQty(int inStockQty) { this.inStockQty = inStockQty; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Furniture{" +
                "id=" + furnitureId +
                ", itemName='" + itemName + '\'' +
                ", category='" + category + '\'' +
                ", material='" + material + '\'' +
                ", color='" + color + '\'' +
                ", roomType='" + roomType + '\'' +
                ", price=" + price +
                ", weightLbs=" + weightLbs +
                ", assembled=" + assembled +
                ", inStockQty=" + inStockQty +
                ", reorderLevel=" + reorderLevel +
                ", createdAt=" + createdAt +
                '}';
    }
}
