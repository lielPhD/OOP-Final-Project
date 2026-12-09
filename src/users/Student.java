package users;

public class Student extends Borrower {
    public static final int ACCESS_LEVEL = 3;

    private String studentNumber;
    private String program;
    private int yearLevel;

    public Student() {}

    public Student(String id, String username, String email, String password, int creditScore,
                   String studentNumber, String program, int yearLevel) {
        super(id, username, email, password, ACCESS_LEVEL, creditScore);
        this.studentNumber = studentNumber;
        this.program = program;
        this.yearLevel = yearLevel;
    }

    @Override
    public int getAccessLevel() { return ACCESS_LEVEL; }

    public String getStudentNumber() { return studentNumber; }
    public String getProgram() { return program; }
    public int getYearLevel() { return yearLevel; }
}
