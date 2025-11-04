/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import utils.DBContext;

/**
 *
 * @author uydat
 */
public class HumanDAO implements IHumanDAO {

    // Store failed login attempts in memory (in a production system, this should be in a database)
    private static final Map<String, Integer> failedLoginAttempts = new HashMap<>();

    @Override
    public List<HumanDTO> getAllHumans() {
        List<HumanDTO> humans = new ArrayList<>();
        String sql = "SELECT * FROM Human";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql);  ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                HumanDTO human = new HumanDTO(
                        rs.getInt("humanId"),
                        rs.getString("humanName"),
                        rs.getDate("dob"),
                        rs.getBoolean("gender"),
                        rs.getInt("typeId"),
                        rs.getString("userHuman"),
                        rs.getString("passHuman"),
                        rs.getString("role"),
                        rs.getBoolean("isActive")
                );
                humans.add(human);
            }
        } catch (SQLException e) {
            System.out.println("Error getting all humans: " + e.getMessage());
        }
        return humans;
    }

    @Override
    public HumanDTO getHumanById(int humanId) {
        String sql = "SELECT * FROM Human WHERE humanId = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, humanId);
            try ( ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new HumanDTO(
                            rs.getInt("humanId"),
                            rs.getString("humanName"),
                            rs.getDate("dob"),
                            rs.getBoolean("gender"),
                            rs.getInt("typeId"),
                            rs.getString("userHuman"),
                            rs.getString("passHuman"),
                            rs.getString("role"),
                            rs.getBoolean("isActive")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting human by ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public HumanDTO getHumanByUsername(String username) {
        String sql = "SELECT * FROM Human WHERE userHuman = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            try ( ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new HumanDTO(
                            rs.getInt("humanId"),
                            rs.getString("humanName"),
                            rs.getDate("dob"),
                            rs.getBoolean("gender"),
                            rs.getInt("typeId"),
                            rs.getString("userHuman"),
                            rs.getString("passHuman"),
                            rs.getString("role"),
                            rs.getBoolean("isActive")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting human by username: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean createHuman(HumanDTO human) {
        String sql = "INSERT INTO Human (humanId, humanName, dob, gender, typeId, userHuman, passHuman, role, isActive) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, human.getHumanId());
            stmt.setString(2, human.getHumanName());
            stmt.setDate(3, new java.sql.Date(human.getDob().getTime()));
            stmt.setBoolean(4, human.isGender());
            stmt.setInt(5, human.getTypeId());
            stmt.setString(6, human.getUserHuman());
            stmt.setString(7, human.getPassHuman());
            stmt.setString(8, human.getRole());
            stmt.setBoolean(9, human.isActive());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error creating human: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateHuman(HumanDTO human) {
        String sql = "UPDATE Human SET humanName = ?, dob = ?, gender = ?, typeId = ?, "
                + "userHuman = ?, passHuman = ?, role = ?, isActive = ? WHERE humanId = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, human.getHumanName());
            stmt.setDate(2, new java.sql.Date(human.getDob().getTime()));
            stmt.setBoolean(3, human.isGender());
            stmt.setInt(4, human.getTypeId());
            stmt.setString(5, human.getUserHuman());
            stmt.setString(6, human.getPassHuman());
            stmt.setString(7, human.getRole());
            stmt.setBoolean(8, human.isActive());
            stmt.setInt(9, human.getHumanId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error updating human: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteHuman(int humanId) {
        String sql = "DELETE FROM Human WHERE humanId = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, humanId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting human: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateStatus(int humanId, boolean isActive) {
        String sql = "UPDATE Human SET isActive = ? WHERE humanId = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isActive);
            stmt.setInt(2, humanId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error updating human status: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean validateLogin(String username, String password) {
        String sql = "SELECT * FROM Human WHERE userHuman = ? AND passHuman = ? AND isActive = 1";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try ( ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // If a record is found, login is valid
            }
        } catch (SQLException e) {
            System.out.println("Error validating login: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean checkUsername(String username) {
        String sql = "SELECT COUNT(*) FROM Human WHERE userHuman = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try ( ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking username: " + e.getMessage());
        }
        return false;
    }

    @Override
    public int getFailedLoginAttempts(String username) {
        return failedLoginAttempts.getOrDefault(username, 0);
    }

    @Override
    public void updateFailedLoginAttempts(String username, int attempts) {
        failedLoginAttempts.put(username, attempts);

        // If attempts >= 3, lock the account
        if (attempts >= 3) {
            // Update isActive to false (0) in the database
            String sql = "UPDATE Human SET isActive = 0 WHERE userHuman = ?";
            try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, username);
                stmt.executeUpdate();
            } catch (SQLException e) {
                System.out.println("Error locking account: " + e.getMessage());
            }
        }
    }

    @Override
    public void resetFailedLoginAttempts(String username) {
        failedLoginAttempts.remove(username);
    }

    @Override
    public int getNextHumanId() {
        String sql = "SELECT MAX(humanId) FROM Human";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql);  ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                int maxId = rs.getInt(1);
                return maxId + 1;  // ID tiếp theo = MAX ID + 1
            }
            return 1;  // Nếu chưa có dữ liệu, bắt đầu từ 1
        } catch (SQLException e) {
            System.out.println("Error getting next human ID: " + e.getMessage());
            return 1;
        }
    }
}
