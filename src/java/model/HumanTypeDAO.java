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
import java.util.List;
import utils.DBContext;

/**
 *
 * @author uydat
 */
public class HumanTypeDAO implements IHumanTypeDAO {

    @Override
    public List<HumanTypeDTO> getAllTypes() {
        List<HumanTypeDTO> types = new ArrayList<>();
        String sql = "SELECT * FROM HumanType";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql);  ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                HumanTypeDTO type = new HumanTypeDTO(
                        rs.getInt("typeId"),
                        rs.getString("typeName")
                );
                types.add(type);
            }
        } catch (SQLException e) {
            System.out.println("Error getting all human types: " + e.getMessage());
        }
        return types;
    }

    @Override
    public HumanTypeDTO getTypeById(int typeId) {
        String sql = "SELECT * FROM HumanType WHERE typeId = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, typeId);
            try ( ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new HumanTypeDTO(
                            rs.getInt("typeId"),
                            rs.getString("typeName")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting human type by ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean createType(HumanTypeDTO type) {
        String sql = "INSERT INTO HumanType (typeId, typeName) VALUES (?, ?)";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, type.getTypeId());
            stmt.setString(2, type.getTypeName());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error creating human type: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateType(HumanTypeDTO type) {
        String sql = "UPDATE HumanType SET typeName = ? WHERE typeId = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type.getTypeName());
            stmt.setInt(2, type.getTypeId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error updating human type: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteType(int typeId) {
        String sql = "DELETE FROM HumanType WHERE typeId = ?";

        try ( Connection conn = DBContext.getConnection();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, typeId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting human type: " + e.getMessage());
            return false;
        }
    }
}
