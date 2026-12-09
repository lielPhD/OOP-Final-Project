package users;

public class Faculty extends Borrower {
    public static final int ACCESS_LEVEL = 2;

    private String staffId;
    private String department;
    private String college;

    public Faculty() {}

    public Faculty(String id, String username, String email, String password, int creditScore,
                   String staffId, String department, String college) {
        super(id, username, email, password, ACCESS_LEVEL, creditScore);
        this.staffId = staffId;
        this.department = department;
        this.college = college;
    }

    @Override
    public int getAccessLevel() { return ACCESS_LEVEL; }

    public String getStaffId() { return staffId; }
    public String getDepartment() { return department; }
    public String getCollege() { return college; }
}
