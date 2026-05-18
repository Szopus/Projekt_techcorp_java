package com.university.techcorp.events;

import com.university.techcorp.domain.Company;

public class EquipmentFailureEvent implements GameEvent {

    @Override
    public void apply(Company company) {
        int cost = 3000;
        company.reduceCash(cost);
        System.out.println("Equipment failure! Repair cost: -" + cost + " cash.");
    }
}
