package com.example.bank;

import com.example.bank.domain.CommissionPolicy;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class CommissionPolicyStrategiesTest {

    @Test
    void fixedPolicyChargesSameFeeForAnyAmount() {
        CommissionPolicy policy = new FixedCommissionPolicy(50);

        assertEquals(50.0, policy.calculate(100));
        assertEquals(50.0, policy.calculate(500_000));
    }

    @Test
    void progressivePolicyChargesOnlyAboveThreshold() {
        CommissionPolicy policy = new ProgressiveCommissionPolicy(100_000, 0.015);

        assertEquals(0.0, policy.calculate(100_000));
        assertEquals(3000.0, policy.calculate(200_000), 0.001);
    }

    @Test
    void weekendPolicyChargesOnSaturday() {
        Clock saturday = Clock.fixed(Instant.parse("2026-12-26T10:00:00Z"), ZoneOffset.UTC);
        CommissionPolicy policy = new WeekendCommissionPolicy(saturday, 0.01);

        assertEquals(1000.0, policy.calculate(100_000));
    }

    @Test
    void weekendPolicyChargesNothingOnMonday() {
        Clock monday = Clock.fixed(Instant.parse("2026-12-28T10:00:00Z"), ZoneOffset.UTC);
        CommissionPolicy policy = new WeekendCommissionPolicy(monday, 0.01);

        assertEquals(0.0, policy.calculate(100_000));
    }
}
