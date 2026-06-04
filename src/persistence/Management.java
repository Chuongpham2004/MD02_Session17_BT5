package persistence;

import entity.Employee;
import entity.Project;
import utils.ConnectionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Management {
    private boolean isAssignmentExist(int employeeId, int projectId) {
        String sql = "SELECT COUNT(*) FROM assignments WHERE employee_id = ? AND project_id = ?";
        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setInt(1, employeeId);
            preparedStatement.setInt(2, projectId);
            ResultSet rs = preparedStatement.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking assignment existence: " + e.getMessage());
        }
        return false;
    }

    private boolean checkExits(String sql, Object param) {
        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            if (param instanceof String) {
                preparedStatement.setString(1, (String) param);
            } else if (param instanceof Integer) {
                preparedStatement.setInt(1, (Integer) param);
            }
            ResultSet rs = preparedStatement.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking existence: " + e.getMessage());
        }
        return false;
    }

    private boolean isEmployeeNameDuplicate(String name) {
        String sql = "SELECT COUNT(*) FROM employees WHERE name = ?";
        return checkExits(sql, name);
    }

    private boolean isProjectNameDuplicate(String name) {
        String sql = "SELECT COUNT(*) FROM projects WHERE name = ?";
        return checkExits(sql, name);
    }

    public boolean isEmployeeExist(int id) {
        String sql = "SELECT COUNT(*) FROM employees WHERE id = ?";
        return checkExits(sql, id);
    }

    public boolean isProjectExist(int id) {
        String sql = "SELECT COUNT(*) FROM projects WHERE id = ?";
        return checkExits(sql, id);
    }

    public boolean addEmployee(Employee employee) {
        if (isEmployeeNameDuplicate(employee.getName())) {
            System.out.println("=> LỖI: Nhân viên có tên '" + employee.getName() + "' đã tồn tại!");
            return false;
        }

        String sql = "CALL add_employee(?, ?, ?)";
        try (Connection conn = ConnectionDB.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setString(1, employee.getName());
            cstmt.setString(2, employee.getDepartment());
            cstmt.setBigDecimal(3, java.math.BigDecimal.valueOf(employee.getSalary()));
            cstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Lỗi hệ thống khi thêm nhân viên: " + e.getMessage());
            return false;
        }
    }

    public boolean addProject(Project project) {
        if (isProjectNameDuplicate(project.getName())) {
            System.out.println("=> LỖI: Dự án có tên '" + project.getName() + "' đã tồn tại!");
            return false;
        }

        String sql = "CALL add_project(?, ?)";
        try (Connection conn = ConnectionDB.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setString(1, project.getName());
            cstmt.setBigDecimal(2, java.math.BigDecimal.valueOf(project.getBudget()));
            cstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Lỗi hệ thống khi thêm dự án: " + e.getMessage());
            return false;
        }
    }

    public boolean assignEmployeeToProject(int employeeId, int projectId, String role) {
        if (!isEmployeeExist(employeeId)) {
            System.out.println("=> LỖI: Không tìm thấy nhân viên mang ID = " + employeeId);
            return false;
        }
        if (!isProjectExist(projectId)) {
            System.out.println("=> LỖI: Không tìm thấy dự án mang ID = " + projectId);
            return false;
        }
        if (isAssignmentExist(employeeId, projectId)) {
            System.out.println("=> LỖI: Nhân viên này đang làm dự án này rồi, không thể gán lại!");
            return false;
        }

        String sql = "CALL assign_employee(?, ?, ?)";
        try (Connection conn = ConnectionDB.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setInt(1, employeeId);
            cstmt.setInt(2, projectId);
            cstmt.setString(3, role);
            cstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Lỗi hệ thống khi phân công: " + e.getMessage());
            return false;
        }
    }

    public boolean updateEmployeeSalary(int employeeId, double newSalary) {
        if (!isEmployeeExist(employeeId)) {
            System.out.println("=> LỖI: Không tìm thấy nhân viên mang ID = " + employeeId);
            return false;
        }

        String sql = "CALL update_employee_salary(?, ?)";
        try (Connection conn = ConnectionDB.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setInt(1, employeeId);
            cstmt.setBigDecimal(2, java.math.BigDecimal.valueOf(newSalary));
            cstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Lỗi hệ thống khi cập nhật lương: " + e.getMessage());
            return false;
        }
    }

    public List<AssignmentDetail> listEmployeesAndProjects() {
        List<AssignmentDetail> list = new ArrayList<>();
        String sql = "SELECT * FROM list_employees_and_projects()";

        try (Connection conn = ConnectionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new AssignmentDetail(
                        rs.getString("employee_name"),
                        rs.getString("department"),
                        rs.getString("project_name"),
                        rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách phân công: " + e.getMessage());
        }
        return list;
    }

    public static class AssignmentDetail {
        private String employeeName;
        private String department;
        private String projectName;
        private String role;

        public AssignmentDetail(String employeeName, String department, String projectName, String role) {
            this.employeeName = employeeName;
            this.department = department;
            this.projectName = projectName;
            this.role = role;
        }

        @Override
        public String toString() {
            return String.format("%-20s | %-15s | %-25s | %-15s", employeeName, department, projectName, role);
        }
    }
}
