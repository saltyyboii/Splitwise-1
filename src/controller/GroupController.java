package controller;

import model.Group;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for group-related operations
 */
public class GroupController {
    private Connection connection;

    public GroupController() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all groups for a user
     */
    public List<Group> getUserGroups(int userId) {
        List<Group> groups = new ArrayList<>();
        String sql = "SELECT g.*, u.name AS creator_name, " +
                "(SELECT COUNT(*) FROM user_groups ug WHERE ug.group_id = g.id) AS member_count " +
                "FROM `groups` g " +
                "JOIN user_groups ug ON g.id = ug.group_id " +
                "JOIN users u ON g.created_by = u.id " +
                "WHERE ug.user_id = ? AND g.is_active = TRUE " +
                "ORDER BY g.created_on DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Group group = new Group();
                group.setId(rs.getInt("id"));
                group.setName(rs.getString("name"));
                group.setDescription(rs.getString("description"));
                group.setCreatedBy(rs.getInt("created_by"));
                group.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
                group.setActive(rs.getBoolean("is_active"));
                groups.add(group);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user groups: " + e.getMessage());
            e.printStackTrace();
        }

        return groups;
    }

    /**
     * Create a new group
     */
    public int createGroup(Group group, int creatorId) {
        String groupSql = "INSERT INTO `groups` (name, description, created_by, is_active) VALUES (?, ?, ?, TRUE)";
        String memberSql = "INSERT INTO user_groups (user_id, group_id, is_admin) VALUES (?, ?, TRUE)";

        try {
            connection.setAutoCommit(false);

            // Create group
            PreparedStatement groupStmt = connection.prepareStatement(groupSql, Statement.RETURN_GENERATED_KEYS);
            groupStmt.setString(1, group.getName());
            groupStmt.setString(2, group.getDescription());
            groupStmt.setInt(3, creatorId);
            groupStmt.executeUpdate();

            ResultSet rs = groupStmt.getGeneratedKeys();
            int groupId = 0;
            if (rs.next()) {
                groupId = rs.getInt(1);
            }

            // Add creator as admin member
            PreparedStatement memberStmt = connection.prepareStatement(memberSql);
            memberStmt.setInt(1, creatorId);
            memberStmt.setInt(2, groupId);
            memberStmt.executeUpdate();

            connection.commit();
            return groupId;

        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
            System.err.println("Error creating group: " + e.getMessage());
            e.printStackTrace();
            return -1;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }

    /**
     * Add member to group
     */
    public boolean addMemberToGroup(int groupId, int userId) {
        String sql = "INSERT INTO user_groups (user_id, group_id, is_admin) VALUES (?, ?, FALSE)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, groupId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding member to group: " + e.getMessage());
            return false;
        }
    }

    /**
     * Remove member from group
     */
    public boolean removeMemberFromGroup(int groupId, int userId) {
        String sql = "DELETE FROM user_groups WHERE group_id = ? AND user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error removing member from group: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get group members
     */
    public List<String> getGroupMembers(int groupId) {
        List<String> members = new ArrayList<>();
        String sql = "SELECT u.name FROM users u " +
                "JOIN user_groups ug ON u.id = ug.user_id " +
                "WHERE ug.group_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                members.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching group members: " + e.getMessage());
        }

        return members;
    }

    /**
     * Delete group (soft delete)
     */
    public boolean deleteGroup(int groupId) {
        String sql = "UPDATE `groups` SET is_active = FALSE WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting group: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get group by ID
     */
    public Group getGroupById(int groupId) {
        String sql = "SELECT * FROM `groups` WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Group group = new Group();
                group.setId(rs.getInt("id"));
                group.setName(rs.getString("name"));
                group.setDescription(rs.getString("description"));
                group.setCreatedBy(rs.getInt("created_by"));
                group.setCreatedOn(rs.getTimestamp("created_on").toLocalDateTime());
                group.setActive(rs.getBoolean("is_active"));
                return group;
            }
        } catch (SQLException e) {
            System.err.println("Error fetching group: " + e.getMessage());
        }

        return null;
    }
}
