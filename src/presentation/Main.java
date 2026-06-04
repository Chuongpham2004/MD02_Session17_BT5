package presentation;

import entity.Employee;
import entity.Project;
import persistence.Management;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Management management = new Management();

    public static void main(String[] args) {
        int choice = -1;

        while (true) {
            System.out.println("\n===== HỆ THỐNG QUẢN LÝ NHÂN VIÊN & DỰ ÁN =====");
            System.out.println("1. Thêm nhân viên mới");
            System.out.println("2. Thêm dự án mới");
            System.out.println("3. Gán nhân viên vào dự án");
            System.out.println("4. Hiển thị danh sách phân công");
            System.out.println("5. Cập nhật lương nhân viên");
            System.out.println("0. Thoát chương trình");
            System.out.println("==============================================");
            System.out.print("Nhập lựa chọn của bạn: ");

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("=> LỖI: Vui lòng nhập một số nguyên từ 0 đến 5!");
                continue;
            }

            switch (choice) {
                case 1:
                    handleAddEmployee();
                    break;
                case 2:
                    handleAddProject();
                    break;
                case 3:
                    handleAssignEmployee();
                    break;
                case 4:
                    handleListAssignments();
                    break;
                case 5:
                    handleUpdateSalary();
                    break;
                case 0:
                    System.out.println("\nĐang đóng hệ thống... Hẹn gặp lại!");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("=> Lựa chọn không hợp lệ. Vui lòng thử lại.");
                    break;
            }
        }
    }


    private static void handleAddEmployee() {
        System.out.println("\n--- Thêm Nhân Viên Mới ---");
        try {
            System.out.print("Nhập tên nhân viên: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("=> LỖI: Tên không được để trống!");
                return;
            }

            System.out.print("Nhập phòng ban: ");
            String department = scanner.nextLine().trim();
            if (department.isEmpty()) {
                System.out.println("=> LỖI: Phòng ban không được để trống!");
                return;
            }

            System.out.print("Nhập mức lương: ");
            double salary = Double.parseDouble(scanner.nextLine().trim());
            if (salary < 0) {
                System.out.println("=> LỖI: Mức lương không được là số âm!");
                return;
            }

            Employee employee = new Employee(name, department, salary);
            if (management.addEmployee(employee)) {
                System.out.println("=> Thêm nhân viên thành công!");
            }
        } catch (NumberFormatException e) {
            System.out.println("=> LỖI: Mức lương bắt buộc phải là số!");
        }
    }

    private static void handleAddProject() {
        System.out.println("\n--- Thêm Dự Án Mới ---");
        try {
            System.out.print("Nhập tên dự án: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("=> LỖI: Tên dự án không được để trống!");
                return;
            }

            System.out.print("Nhập ngân sách dự án: ");
            double budget = Double.parseDouble(scanner.nextLine().trim());
            if (budget < 0) {
                System.out.println("=> LỖI: Ngân sách không được là số âm!");
                return;
            }

            Project project = new Project(name, budget);
            if (management.addProject(project)) {
                System.out.println("=> Thêm dự án thành công!");
            }
        } catch (NumberFormatException e) {
            System.out.println("=> LỖI: Ngân sách bắt buộc phải là số!");
        }
    }

    private static void handleAssignEmployee() {
        System.out.println("\n--- Phân Công Nhân Viên Vào Dự Án ---");
        try {
            System.out.print("Nhập ID nhân viên: ");
            int employeeId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Nhập ID dự án: ");
            int projectId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Nhập vai trò (Ví dụ: Developer, Tester, PM...): ");
            String role = scanner.nextLine().trim();
            if (role.isEmpty()) {
                System.out.println("=> LỖI: Vai trò không được để trống!");
                return;
            }

            if (management.assignEmployeeToProject(employeeId, projectId, role)) {
                System.out.println("=> Phân công công việc thành công!");
            }
        } catch (NumberFormatException e) {
            System.out.println("=> LỖI: ID nhân viên và ID dự án bắt buộc phải là số nguyên!");
        }
    }

    private static void handleListAssignments() {
        System.out.println("\n--- Danh Sách Phân Công Công Việc ---");
        List<Management.AssignmentDetail> list = management.listEmployeesAndProjects();

        if (list.isEmpty()) {
            System.out.println("=> Hệ thống hiện chưa có bản ghi phân công nào.");
        } else {
            System.out.printf("%-20s | %-15s | %-25s | %-15s\n", "Tên Nhân Viên", "Phòng Ban", "Tên Dự Án", "Vai Trò");
            System.out.println("-----------------------------------------------------------------------------------");
            for (Management.AssignmentDetail detail : list) {
                System.out.println(detail.toString());
            }
        }
    }

    private static void handleUpdateSalary() {
        System.out.println("\n--- Cập Nhật Lương Nhân Viên ---");
        try {
            System.out.print("Nhập ID nhân viên cần cập nhật: ");
            int employeeId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Nhập mức lương mới: ");
            double newSalary = Double.parseDouble(scanner.nextLine().trim());
            if (newSalary < 0) {
                System.out.println("=> LỖI: Mức lương không được là số âm!");
                return;
            }

            if (management.updateEmployeeSalary(employeeId, newSalary)) {
                System.out.println("=> Cập nhật lương thành công!");
            }
        } catch (NumberFormatException e) {
            System.out.println("=> LỖI: ID phải là số nguyên và Lương phải là số!");
        }
    }
}