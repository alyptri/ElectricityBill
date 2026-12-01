package com.example.electricitybill;

public class BillCalculator {

    // Block sizes (kWh) and rates (RM per kWh)
    private static final int[] BLOCK_LIMITS = {200, 100, 300, Integer.MAX_VALUE};
    private static final double[] BLOCK_RATES = {0.218, 0.334, 0.516, 0.546};

    public static double calculateTotalCharges(int units) {
        double total = 0;
        int remaining = units;

        for (int i = 0; i < BLOCK_LIMITS.length && remaining > 0; i++) {
            int unitsInBlock = Math.min(remaining, BLOCK_LIMITS[i]);
            total += unitsInBlock * BLOCK_RATES[i];
            remaining -= unitsInBlock;
        }
        return total;
    }

    public static double calculateFinalCost(double totalCharges, int rebatePercent) {
        return totalCharges - (totalCharges * rebatePercent / 100.0);
    }
}
