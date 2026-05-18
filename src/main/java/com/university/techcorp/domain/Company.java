package com.university.techcorp.domain;

import java.util.ArrayList;
import java.util.List;

public class Company {

    private String name;
    private double cash;
    private List<Employee> employees;
    private List<Project> projects;
    private static final double TARGET_VALUE = 100000;

    public Company(String name, double cash) {
        this.name = name;
        this.cash = cash;
        this.employees = new ArrayList<>();
        this.projects = new ArrayList<>();
    }

    public void hire(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        employees.add(employee);
    }

    public boolean hireEmployee(Employee employee, int skill) {
        if (employee == null) {
            System.out.println("Cannot hire null employee.");
            return false;
        }
        
        if (skill < 1 || skill > 10) {
            System.out.println("Invalid skill level. Must be between 1 and 10.");
            return false;
        }
        
        int recruitmentCost = 500 + (skill * 200);
        
        if (cash >= recruitmentCost) {
            reduceCash(recruitmentCost);
            employees.add(employee);
            System.out.println("Hired " + employee.getName() + " for " + recruitmentCost + " cash.");
            return true;
        } else {
            System.out.println("Not enough cash! Need " + recruitmentCost + " cash.");
            return false;
        }
    }

    public boolean addProject(Project project) {
        if (project == null) {
            return false;
        }
        
        int setupCost = project.getSetupCost();
        if (cash >= setupCost) {
            reduceCash(setupCost);
            projects.add(project);
            System.out.println("Started project: " + project.getName() + " (cost: " + setupCost + " cash)");
            return true;
        } else {
            System.out.println("Not enough cash for project setup! Need " + setupCost + " cash.");
            return false;
        }
    }

    public void collectProjectBonus(Project project) {
        int bonus = project.getCashBonus();
        addCash(bonus);
        project.setBonusClaimed(true);
        System.out.println("Project '" + project.getName() + "' completed! Bonus: +" + bonus + " cash.");
    }

    public void paySalaries() {
        double totalSalaries = 0;
        for (Employee e : employees) {
            totalSalaries += e.getSalary();
        }
        if (totalSalaries > 0) {
            reduceCash(totalSalaries);
            System.out.println("Salaries paid: " + totalSalaries + " cash.");
        }
    }

    public boolean isBankrupt() {
        return cash < 0;
    }

    public boolean reachedTargetValue() {
        return calculateCompanyValue() >= TARGET_VALUE;
    }

    public boolean allProjectsFinished() {
        if (projects.isEmpty()) {
            return false;
        }
        for (Project p : projects) {
            if (!p.isFinished()) {
                return false;
            }
        }
        return true;
    }

    public double calculateCompanyValue() {
        double projectValue = 0;
        for (Project p : projects) {
            if (p.isFinished()) {
                projectValue += p.getCashBonus();
            }
        }
        return cash + projectValue;
    }

    public void reduceCash(double amount) {
        cash -= amount;
    }

    public void addCash(double amount) {
        cash += amount;
    }

    public String getName() {
        return name;
    }

    public double getCash() {
        return cash;
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public List<Project> getProjects() {
        return projects;
    }

    public static double getTargetValue() {
        return TARGET_VALUE;
    }
}
