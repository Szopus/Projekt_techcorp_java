package com.university.techcorp.domain;

import java.util.ArrayList;
import java.util.List;

public class Project {

    private String name;
    private int requiredWork;
    private int progress;
    private List<Employee> team;
    private ProjectStatus status;
    private int cashBonus;
    private int setupCost;
    private boolean bonusClaimed;

    // Konstruktor prosty (dla kompatybilności z Main.java)
    public Project(String name, int requiredWork) {
        this(name, requiredWork, 0, 0);
    }

    // Konstruktor pełny (dla losowych projektów)
    public Project(String name, int requiredWork, int setupCost, int cashBonus) {
        this.name = name;
        this.requiredWork = requiredWork;
        this.setupCost = setupCost;
        this.cashBonus = cashBonus;
        this.progress = 0;
        this.team = new ArrayList<>();
        this.status = ProjectStatus.PLANNED;
        this.bonusClaimed = false;
    }

    public void addEmployee(Employee employee) {
        team.add(employee);
    }

    public void start() {
        if (status == ProjectStatus.PLANNED) {
            status = ProjectStatus.IN_PROGRESS;
        }
    }

    public void workOneTurn() {
        if (status != ProjectStatus.IN_PROGRESS) {
            return;
        }
        for (Employee e : team) {
            progress += e.work();
        }
        if (progress >= requiredWork) {
            progress = requiredWork;
            status = ProjectStatus.FINISHED;
        }
    }

    public boolean isFinished() {
        return status == ProjectStatus.FINISHED;
    }

    public boolean isBonusClaimed() {
        return bonusClaimed;
    }

    public void setBonusClaimed(boolean claimed) {
        this.bonusClaimed = claimed;
    }

    public String getName() {
        return name;
    }

    public int getProgress() {
        return progress;
    }

    public int getRequiredWork() {
        return requiredWork;
    }

    public int getCashBonus() {
        return cashBonus;
    }

    public int getSetupCost() {
        return setupCost;
    }

    public int getCompletionPercentage() {
        if (requiredWork == 0) return 0;
        return (progress * 100) / requiredWork;
    }

    public ProjectStatus getStatus() {
        return status;
    }
}
