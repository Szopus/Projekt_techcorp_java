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
    private GameResult result;
    private static final int MAX_TURNS = 20;

    public GameEngine(Company company, ConsoleUI ui) {
        this.company = company;
        this.ui = ui;
        this.turn = 1;
        this.running = true;
        this.result = GameResult.IN_PROGRESS;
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

            if (running) {
                evaluateGameResult();
                turn++;
            }
        }

        showFinalResult();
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

    private void evaluateGameResult() {
        if (company.isBankrupt()) {
            result = GameResult.PLAYER_LOSES;
            running = false;
            ui.showMessage("GAME OVER: Company is bankrupt!");
            return;
        }

        if (company.allProjectsFinished()) {
            result = GameResult.PLAYER_WINS;
            running = false;
            ui.showMessage("GAME OVER: All projects completed successfully!");
            return;
        }

        if (turn >= MAX_TURNS) {
            double companyValue = company.calculateCompanyValue();
            if (companyValue >= 100000) {
                result = GameResult.PLAYER_WINS;
                ui.showMessage("GAME OVER: Target company value reached!");
            } else {
                result = GameResult.PLAYER_LOSES;
                ui.showMessage("GAME OVER: Not enough value after " + MAX_TURNS + " turns.");
            }
            running = false;
        }
    }

    private void showFinalResult() {
        System.out.println();
        System.out.println("========== GAME OVER ==========");
        System.out.println("Result: " + result);
        System.out.println("Turns played: " + turn);
        System.out.println("Final cash: " + company.getCash());
        System.out.println("Company value: " + company.calculateCompanyValue());
        System.out.println("================================");
    }
}
