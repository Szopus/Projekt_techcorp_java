package com.university.techcorp.ui;

import com.university.techcorp.domain.Company;
import com.university.techcorp.domain.Employee;
import com.university.techcorp.domain.Project;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);
    private static final String[] PROJECT_NAMES = {
        "Mobile App", "Website", "API Integration", 
        "Data Dashboard", "Cloud Migration", "Security Audit",
        "AI Chatbot", "E-commerce Platform", "CRM System"
    };

    public void showTurn(int turn) {
        System.out.println("\n=== TURN " + turn + " / 20 ===");
    }

    public void showCompanyStatus(Company company) {
        System.out.println("Company: " + company.getName());
        System.out.println("Cash: " + company.getCash());
        System.out.println("Employees: " + company.getEmployees().size());
        System.out.println("Projects: " + company.getProjects().size());

        double totalSalaries = 0;
        for (Employee e : company.getEmployees()) {
            totalSalaries += e.getSalary();
        }
        if (totalSalaries > 0) {
            System.out.println("Total salaries per turn: " + totalSalaries);
        }

        for (Project p : company.getProjects()) {
            String bonusInfo = p.isBonusClaimed() ? "" : " [Bonus: " + p.getCashBonus() + "]";
            System.out.println("  - " + p.getName() + ": " + p.getProgress() + "/" + p.getRequiredWork() + " (" + p.getStatus() + ")" + bonusInfo);
        }
        
        if (!company.getEmployees().isEmpty()) {
            System.out.println("Team:");
            for (Employee e : company.getEmployees()) {
                System.out.println("    - " + e.getName() + " (Skill: " + e.getSkill() + ", Salary: " + e.getSalary() + ")");
            }
        }
    }

    public void showMenu() {
        System.out.println("\nMenu:");
        System.out.println("1. Work one turn");
        System.out.println("2. Start all planned projects");
        System.out.println("3. Hire Employee");
        System.out.println("4. Add New Project");
        System.out.println("5. Assign Employee to Project");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    public int readChoice() {
        if (!scanner.hasNextInt()) {
            scanner.nextLine();
            return -1;
        }
        int choice = scanner.nextInt();
        scanner.nextLine();
        return choice;
    }

    public HireRequest promptHireEmployee() {
        System.out.println("\n--- Hire Employee ---");
        
        System.out.println("Select Role:");
        System.out.println("1. Developer (Productivity: skill * 2)");
        System.out.println("2. Tester (Productivity: skill * 1)");
        System.out.println("3. Manager (Productivity: skill * 3 - Leadership boost)");
        System.out.print("Choice (1-3): ");
        int roleChoice = readChoice();
        if (roleChoice < 1 || roleChoice > 3) return null;

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        if (name.isBlank()) return null;

        System.out.print("Enter Skill (1-10): ");
        int skill = 0;
        if (scanner.hasNextInt()) {
            skill = scanner.nextInt();
            scanner.nextLine();
        } else {
            scanner.nextLine();
            return null;
        }

        if (skill < 1 || skill > 10) {
            System.out.println("Invalid skill. Must be between 1 and 10.");
            return null;
        }

        // Balanced salary formula: base + skill multiplier
        int salary = 500 + (skill * 300);
        System.out.println("Expected Salary: " + salary + " per turn.");
        System.out.println("Recruitment Cost: " + (500 + (skill * 200)) + " cash.");

        return new HireRequest(roleChoice, name, skill, salary);
    }

    public Project promptAddProject() {
        System.out.println("\n--- Available Projects ---");
        
        Project[] options = new Project[3];
        
        for (int i = 0; i < 3; i++) {
            String name = PROJECT_NAMES[(int)(Math.random() * PROJECT_NAMES.length)];
            int requiredWork = 20 + (int)(Math.random() * 61);
            int setupCost = 2000 + (requiredWork * 50);
            int cashBonus = requiredWork * 250;
            
            options[i] = new Project(name, requiredWork, setupCost, cashBonus);
            
            System.out.println((i + 1) + ". " + name + " | Work: " + requiredWork + " | Cost: " + setupCost + " | Bonus: " + cashBonus);
        }
        System.out.println("0. Cancel");
        
        System.out.print("Select project: ");
        int choice = readChoice();
        
        if (choice >= 1 && choice <= 3) {
            return options[choice - 1];
        }
        
        return null;
    }

    public void promptAssignEmployeeToProject(Company company) {
        System.out.println("\n--- Assign Employee to Project ---");
        
        if (company.getEmployees().isEmpty()) {
            System.out.println("No employees available to assign.");
            return;
        }
        
        if (company.getProjects().isEmpty()) {
            System.out.println("No projects available to assign to.");
            return;
        }

        System.out.println("Available Employees:");
        for (int i = 0; i < company.getEmployees().size(); i++) {
            Employee e = company.getEmployees().get(i);
            System.out.println((i + 1) + ". " + e.getName() + " (Skill: " + e.getSkill() + ")");
        }
        
        System.out.print("Select employee (1-" + company.getEmployees().size() + "): ");
        int empChoice = readChoice();
        if (empChoice < 1 || empChoice > company.getEmployees().size()) {
            System.out.println("Invalid employee selection.");
            return;
        }
        Employee selectedEmployee = company.getEmployees().get(empChoice - 1);

        System.out.println("\nAvailable Projects:");
        for (int i = 0; i < company.getProjects().size(); i++) {
            Project p = company.getProjects().get(i);
            System.out.println((i + 1) + ". " + p.getName() + " (" + p.getStatus() + ")");
        }
        
        System.out.print("Select project (1-" + company.getProjects().size() + "): ");
        int projChoice = readChoice();
        if (projChoice < 1 || projChoice > company.getProjects().size()) {
            System.out.println("Invalid project selection.");
            return;
        }
        Project selectedProject = company.getProjects().get(projChoice - 1);

        selectedProject.addEmployee(selectedEmployee);
        System.out.println("Assigned " + selectedEmployee.getName() + " to project '" + selectedProject.getName() + "'.");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public static class HireRequest {
        public int roleChoice;
        public String name;
        public int skill;
        public int salary;

        public HireRequest(int roleChoice, String name, int skill, int salary) {
            this.roleChoice = roleChoice;
            this.name = name;
            this.skill = skill;
            this.salary = salary;
        }
    }
}
