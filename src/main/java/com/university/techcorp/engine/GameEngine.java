package com.university.techcorp.engine;

import com.university.techcorp.domain.*;
import com.university.techcorp.events.GameEvent;
import com.university.techcorp.events.MarketSlowdownEvent;
import com.university.techcorp.ui.ConsoleUI;

public class GameEngine {

    private Company company;
    private ConsoleUI ui;
    private int turn;
    private boolean running;

    public GameEngine(Company company, ConsoleUI ui) {
        this.company = company;
        this.ui = ui;
        this.turn = 1;
        this.running = true;
    }

    public void run() {
        while (running) {
            ui.showTurn(turn);
            ui.showCompanyStatus(company);
            ui.showMenu();

            int choice = ui.readChoice();

            switch (choice) {
                case 1 -> workOneTurn();
                case 2 -> startPlannedProjects();
                case 3 -> hireEmployee();
                case 4 -> addNewProject();
                case 5 -> assignEmployeeToProject();
                case 0 -> running = false;
                default -> ui.showMessage("Invalid choice.");
            }

            turn++;
        }

        ui.showMessage("Game ended.");
    }

    private void workOneTurn() {
        boolean anyWorked = false;
        for (Project p : company.getProjects()) {
            if (p.getStatus() == ProjectStatus.IN_PROGRESS) {
                p.workOneTurn();
                anyWorked = true;
            }
        }
        
        if (anyWorked) {
            company.paySalaries();
            collectFinishedBonuses();
            ui.showMessage("Work completed for this turn.");
        } else {
            ui.showMessage("No projects are IN_PROGRESS. Start a project first.");
        }
    }

    private void collectFinishedBonuses() {
        for (Project p : company.getProjects()) {
            if (p.isFinished() && !p.isBonusClaimed()) {
                company.collectProjectBonus(p);
            }
        }
    }

    private void startPlannedProjects() {
        boolean started = false;
        for (Project p : company.getProjects()) {
            if (p.getStatus() == ProjectStatus.PLANNED) {
                p.start();
                started = true;
                ui.showMessage("Started project: " + p.getName());
            }
        }
        if (!started) {
            ui.showMessage("No planned projects to start.");
        }
    }

    private void hireEmployee() {
        ConsoleUI.HireRequest req = ui.promptHireEmployee();
        if (req == null) {
            ui.showMessage("Hiring cancelled.");
            return;
        }

        Employee newEmployee = null;
        switch (req.roleChoice) {
            case 1 -> newEmployee = new Developer(req.name, req.skill, req.salary);
            case 2 -> newEmployee = new Tester(req.name, req.skill, req.salary);
            case 3 -> newEmployee = new Manager(req.name, req.skill, req.salary);
        }

        if (newEmployee != null) {
            company.hireEmployee(newEmployee, req.skill);
        }
    }

    private void addNewProject() {
        Project selected = ui.promptAddProject();
        if (selected == null) {
            ui.showMessage("Project selection cancelled.");
            return;
        }

        company.addProject(selected);
    }

    private void assignEmployeeToProject() {
        ui.promptAssignEmployeeToProject(company);
    }
}
