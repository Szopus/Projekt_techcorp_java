package com.university.techcorp.events;

import com.university.techcorp.domain.Company;

public class ProductivityBoostEvent implements GameEvent {

    @Override
    public void apply(Company company) {
        int bonus = 5000;
        company.addCash(bonus);
        System.out.println("Productivity boost! Company gained " + bonus + " cash from efficiency improvements.");
    }
}
