package fr.ensicaen.genielogiciel.project.model;

public class MachineM1 extends Machine {
    
    private double processingTime = 10;
    private double failureRate = 0;
    private double repairTime = 5;

    protected void setProcessingTime(double processingTime) {
        this.processingTime = processingTime;
    }

    @Override
    protected double getProcessingTime() {
        return this.processingTime;
    }

    protected void setFailureRate(double failureRate) {
        this.failureRate = failureRate;
    }

    @Override
    protected double getFailureRate() {
        return this.failureRate;
    }

    protected void setRepairTime(double repairTime) {
        this.repairTime = repairTime;
    }

    @Override
    protected double getRepairTime() {
        return this.repairTime;
    }
}
