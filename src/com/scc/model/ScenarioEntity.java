package com.scc.model;

public class ScenarioEntity {
    private int violationId;
    private String driverName;
    private String plateNumber;
    private String violationType;
    private String location;
    private String dateRecorded;
    private String status;

    public ScenarioEntity() {}

    public ScenarioEntity(int violationId, String driverName, String plateNumber, String violationType, String location, String dateRecorded, String status) {
        this.violationId = violationId;
        this.driverName = driverName;
        this.plateNumber = plateNumber;
        this.violationType = violationType;
        this.location = location;
        this.dateRecorded = dateRecorded;
        this.status = status;
    }

    public int getViolationId() { return violationId; }
    public void setViolationId(int violationId) { this.violationId = violationId; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getViolationType() { return violationType; }
    public void setViolationType(String violationType) { this.violationType = violationType; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDateRecorded() { return dateRecorded; }
    public void setDateRecorded(String dateRecorded) { this.dateRecorded = dateRecorded; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
