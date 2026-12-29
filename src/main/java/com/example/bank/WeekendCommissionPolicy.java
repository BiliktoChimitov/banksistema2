package com.example.bank;

import com.example.bank.domain.CommissionPolicy;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;

public class WeekendCommissionPolicy implements CommissionPolicy {
    private final Clock clock;
    private final double rate;

    public WeekendCommissionPolicy(Clock clock, double rate) {
        this.clock = clock;
        this.rate = rate;
    }

    @Override
    public double calculate(double amount) {
        DayOfWeek day = LocalDate.now(clock).getDayOfWeek();
        boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
        return weekend ? amount * rate : 0;
    }
}
