package com.university.techcorp.events;

import com.university.techcorp.domain.Company;

public class ClientBonusEvent implements GameEvent {

    @Override
    public void apply(Company company) {
        int bonus = 7000;
        company.addCash(bonus);
        System.out.println("Client bonus! Satisfied client paid extra " + bonus + " cash.");
    }
}
