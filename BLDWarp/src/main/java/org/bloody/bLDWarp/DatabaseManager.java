package org.bloody.bLDWarp.database;

import org.bloody.bLDWarp.BLDWarp;

import java.sql.*;

public class DatabaseManager {
    private Connection connection;

    public void init() {
        try {
            String dbPath = BLDWarp.getInstance().getDataFolder().getAbsolutePath() + "/database.db";
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);

            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS warps (" +
                        "name TEXT PRIMARY KEY," +
                        "world TEXT," +
                        "x DOUBLE," +
                        "y DOUBLE," +
                        "z DOUBLE," +
                        "yaw FLOAT," +
                        "pitch FLOAT" +
                        ")");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void addWarp(String name, String world, double x, double y, double z, float yaw, float pitch) throws SQLException {
        String sql = "INSERT INTO warps(name, world, x, y, z, yaw, pitch) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, world);
            ps.setDouble(3, x);
            ps.setDouble(4, y);
            ps.setDouble(5, z);
            ps.setFloat(6, yaw);
            ps.setFloat(7, pitch);
            ps.executeUpdate();
        }
    }

    public void removeWarp(String name) throws SQLException {
        String sql = "DELETE FROM warps WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
    }

    public ResultSet getWarp(String name) throws SQLException {
        String sql = "SELECT * FROM warps WHERE name = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, name);
        return ps.executeQuery();
    }

    public ResultSet getAllWarps() throws SQLException {
        String sql = "SELECT * FROM warps";
        return connection.createStatement().executeQuery(sql);
    }

    public void clearWarps() throws SQLException {
        connection.createStatement().executeUpdate("DELETE FROM warps");
    }

    public void close() {
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
