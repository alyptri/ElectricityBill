package com.example.electricitybill;

public class Bill {
    private int id;
    private String month;
    private int units;
    private double totalCharges;
    private int rebate;
    private double finalCost;

    public Bill(int id, String month, int units, double totalCharges, int rebate, double finalCost) {
        this.id = id;
        this.month = month;
        this.units = units;
        this.totalCharges = totalCharges;
        this.rebate = rebate;
        this.finalCost = finalCost;
    }

    public Bill(String month, int units, double totalCharges, int rebate, double finalCost) {
        this(-1, month, units, totalCharges, rebate, finalCost);
    }

    public int getId() { return id; }
    public String getMonth() { return month; }
    public int getUnits() { return units; }
    public double getTotalCharges() { return totalCharges; }
    public int getRebate() { return rebate; }
    public double getFinalCost() { return finalCost; }

    public void setMonth(String month) { this.month = month; }
    public void setUnits(int units) { this.units = units; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }
    public void setRebate(int rebate) { this.rebate = rebate; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}
