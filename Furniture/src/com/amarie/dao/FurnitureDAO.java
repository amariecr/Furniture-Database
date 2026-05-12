package com.amarie.dao;

import com.amarie.db.DBConnection;
import com.amarie.model.Furniture;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FurnitureDAO {

    // Toggle this to turn debug logging on/off
    private static final boolean DEBUG = true;

    // ---------- Debug helpers ----------
    private static void log(String msg) {
        if (DEBUG) System.out.println("[DAO] " + msg);
    }

    private static void logSql(String action, String sql) {
        if (DEBUG) {
            System.out.println("\n[DAO] === " + action + " ===");
            System.out.println("[DAO] SQL:\n" + sql.trim());
        }
    }

    private static RuntimeException friendlySqlError(SQLException e, String context) {
        // Common MySQL cases:
        // SQLState 23000 = integrity constraint violation (duplicate key, etc.)
        String state = e.getSQLState();
        int code = e.getErrorCode();

        String msg = e.getMessage();

        if ("23000".equals(state)) {
            // Duplicate item_name unique constraint usually shows as "Duplicate entry"
            if (msg != null && msg.toLowerCase().contains("duplicate")) {
                return new RuntimeException("That item name already exists. Please choose a unique Item Name.", e);
            }
            return new RuntimeException("A database constraint was violated (duplicate or invalid data).", e);
        }

        // Data too long
        if (msg != null && msg.toLowerCase().contains("data too long")) {
            return new RuntimeException("One of your text fields is too long (Item Name max 80, Color max 30).", e);
        }

        // Fallback
        return new RuntimeException("Database error while " + context + " (SQLState=" + state + ", Code=" + code + "): " + msg, e);
    }

    // ---------- CRUD ----------
    public int addFurniture(Furniture f) throws SQLException {
        String sql = """
            INSERT INTO furniture
            (item_name, category, material, color, room_type,
             price, weight_lbs, assembled, in_stock_qty, reorder_level)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        logSql("ADD", sql);
        log("Data: itemName=" + f.getItemName()
                + ", category=" + f.getCategory()
                + ", material=" + f.getMaterial()
                + ", color=" + f.getColor()
                + ", roomType=" + f.getRoomType()
                + ", price=" + f.getPrice()
                + ", weight=" + f.getWeightLbs()
                + ", assembled=" + f.isAssembled()
                + ", stock=" + f.getInStockQty()
                + ", reorder=" + f.getReorderLevel());

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, f.getItemName());
            ps.setString(2, f.getCategory());
            ps.setString(3, f.getMaterial());
            ps.setString(4, f.getColor());
            ps.setString(5, f.getRoomType());
            ps.setBigDecimal(6, f.getPrice());
            ps.setBigDecimal(7, f.getWeightLbs());
            ps.setBoolean(8, f.isAssembled());
            ps.setInt(9, f.getInStockQty());
            ps.setInt(10, f.getReorderLevel());

            int rows = ps.executeUpdate();
            log("Rows inserted: " + rows);

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    log("Generated ID: " + id);
                    return id;
                }
            }
            return -1;

        } catch (SQLException e) {
            throw friendlySqlError(e, "adding furniture");
        }
    }

    public List<Furniture> getAllFurniture() throws SQLException {
        List<Furniture> list = new ArrayList<>();
        String sql = "SELECT * FROM furniture ORDER BY furniture_id";

        logSql("GET ALL", sql);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int count = 0;
            while (rs.next()) {
                Furniture f = new Furniture();
                f.setFurnitureId(rs.getInt("furniture_id"));
                f.setItemName(rs.getString("item_name"));
                f.setCategory(rs.getString("category"));
                f.setMaterial(rs.getString("material"));
                f.setColor(rs.getString("color"));
                f.setRoomType(rs.getString("room_type"));
                f.setPrice(rs.getBigDecimal("price"));
                f.setWeightLbs(rs.getBigDecimal("weight_lbs"));
                f.setAssembled(rs.getBoolean("assembled"));
                f.setInStockQty(rs.getInt("in_stock_qty"));
                f.setReorderLevel(rs.getInt("reorder_level"));
                f.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(f);
                count++;
            }
            log("Rows retrieved: " + count);
            return list;

        } catch (SQLException e) {
            throw friendlySqlError(e, "retrieving furniture");
        }
    }

    public Furniture getFurnitureById(int id) throws SQLException {
        String sql = "SELECT * FROM furniture WHERE furniture_id = ?";

        logSql("GET BY ID", sql);
        log("Param: id=" + id);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Furniture f = new Furniture();
                    f.setFurnitureId(rs.getInt("furniture_id"));
                    f.setItemName(rs.getString("item_name"));
                    f.setCategory(rs.getString("category"));
                    f.setMaterial(rs.getString("material"));
                    f.setColor(rs.getString("color"));
                    f.setRoomType(rs.getString("room_type"));
                    f.setPrice(rs.getBigDecimal("price"));
                    f.setWeightLbs(rs.getBigDecimal("weight_lbs"));
                    f.setAssembled(rs.getBoolean("assembled"));
                    f.setInStockQty(rs.getInt("in_stock_qty"));
                    f.setReorderLevel(rs.getInt("reorder_level"));
                    f.setCreatedAt(rs.getTimestamp("created_at"));
                    log("Found: " + f.getFurnitureId() + " / " + f.getItemName());
                    return f;
                }
            }
            log("No record found for id=" + id);
            return null;

        } catch (SQLException e) {
            throw friendlySqlError(e, "retrieving furniture by id");
        }
    }

    public int updateFurniture(Furniture f) throws SQLException {
        String sql = """
            UPDATE furniture
            SET item_name = ?,
                category = ?,
                material = ?,
                color = ?,
                room_type = ?,
                price = ?,
                weight_lbs = ?,
                assembled = ?,
                in_stock_qty = ?,
                reorder_level = ?
            WHERE furniture_id = ?
        """;

        logSql("UPDATE", sql);
        log("Data: id=" + f.getFurnitureId()
                + ", itemName=" + f.getItemName()
                + ", color=" + f.getColor()
                + ", price=" + f.getPrice()
                + ", stock=" + f.getInStockQty());

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.getItemName());
            ps.setString(2, f.getCategory());
            ps.setString(3, f.getMaterial());
            ps.setString(4, f.getColor());
            ps.setString(5, f.getRoomType());
            ps.setBigDecimal(6, f.getPrice());
            ps.setBigDecimal(7, f.getWeightLbs());
            ps.setBoolean(8, f.isAssembled());
            ps.setInt(9, f.getInStockQty());
            ps.setInt(10, f.getReorderLevel());
            ps.setInt(11, f.getFurnitureId());

            int rows = ps.executeUpdate();
            log("Rows updated: " + rows);
            return rows;

        } catch (SQLException e) {
            throw friendlySqlError(e, "updating furniture");
        }
    }

    public int deleteFurniture(int id) throws SQLException {
        String sql = "DELETE FROM furniture WHERE furniture_id = ?";

        logSql("DELETE", sql);
        log("Param: id=" + id);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            log("Rows deleted: " + rows);
            return rows;

        } catch (SQLException e) {
            throw friendlySqlError(e, "deleting furniture");
        }
    }

    // ---------- Quick DB smoke test ----------
    public void smokeTestConnection() {
        try (Connection conn = DBConnection.getConnection()) {
            log("DB connection OK. Catalog=" + conn.getCatalog());
        } catch (SQLException e) {
            throw new RuntimeException("DB connection failed: " + e.getMessage(), e);
        }
    }
}
