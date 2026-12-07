package dbinterfaces;

import reports.Report;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReportRepository extends JsonRepository {
    private static final String FILE = "reports.json";
    private final List<Report> reports;

    public ReportRepository() throws IOException {
        this.reports = load(FILE, Report.class);
    }

    // ---------- reading ----------
    public List<Report> findAll() { return new ArrayList<>(reports); }

    public Optional<Report> findById(String reportId) {
        return reports.stream()
                .filter(r -> r.getReportId().equals(reportId))
                .findFirst();
    }

    public List<Report> findByBorrower(String borrowerId) {
        return reports.stream()
                .filter(r -> r.getBorrowerId().equals(borrowerId))
                .toList();
    }

    public List<Report> findByEquipment(String equipmentId) {
        return reports.stream()
                .filter(r -> r.getEquipmentId().equals(equipmentId))
                .toList();
    }

    // reports with no return date yet
    public List<Report> findActive() {
        return reports.stream()
                .filter(r -> r.getReturnDate() == null)
                .toList();
    }

    public List<Report> findActiveByBorrower(String borrowerId) {
        return findActive().stream()
                .filter(r -> r.getBorrowerId().equals(borrowerId))
                .toList();
    }

    public List<Report> findOverdue() {
        LocalDate today = LocalDate.now();
        return findActive().stream()
                .filter(r -> r.getDueDate() != null && r.getDueDate().isBefore(today))
                .toList();
    }

    // ---------- writing ----------
    public void add(Report report) throws IOException {
        if (findById(report.getReportId()).isPresent())
            throw new IllegalArgumentException("Report id already exists: " + report.getReportId());
        reports.add(report);
        save(FILE, reports);
    }

    // call after changing an existing report (e.g. setReturnDate)
    public void saveAll() throws IOException { save(FILE, reports); }
    public void saveAll(List<Report> items) throws IOException { save(FILE, items); }

    // generates the next id: RPT-0001, RPT-0002, ...
    public String nextId() {
        int max = reports.stream()
                .map(r -> r.getReportId().replaceAll("\\D", ""))
                .filter(s -> !s.isEmpty())
                .mapToInt(Integer::parseInt)
                .max().orElse(0);
        return String.format("RPT-%04d", max + 1);
    }
}