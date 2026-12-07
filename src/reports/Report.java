package reports;

import java.time.LocalDate;

public class Report {
    private String reportId;
    private String borrowerId;
    private String equipmentId;
    private String purpose;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // null until returned

    public Report() {}
    public Report(String reportId, String borrowerId, String equipmentId, String purpose) {
        this.reportId = reportId;
        this.borrowerId = borrowerId;
        this.equipmentId = equipmentId;
        this.purpose = purpose;
    }

    public String getReportId() { return reportId; }
    public String getBorrowerId() { return borrowerId; }
    public String getEquipmentId() { return equipmentId; }
    public String getPurpose() { return purpose; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public void setReportId(String reportId) { this.reportId = reportId; }
    public void setBorrowerId(String borrowerId) { this.borrowerId = borrowerId; }
    public void setEquipmentId(String equipmentId) { this.equipmentId = equipmentId; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
}
