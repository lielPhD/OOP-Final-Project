package users;

import com.fasterxml.jackson.annotation.JsonIgnore;

public abstract class Borrower extends User {
    private int creditScore;

    public Borrower() {}

    public Borrower(String id, String username, String email, String password,
                    int accessLevel, int creditScore) {
        super(id, username, email, password, accessLevel);
        this.creditScore = creditScore;
    }

    public int getCreditScore() { return creditScore; }

    // Credit system: returned on time +2, returned overdue -5
    public void addCredit(int amount) { creditScore += amount; }
    public void deductCredit(int amount) { creditScore -= amount; }

    // Credit system: > 50 -> 7 days, <= 50 -> 3 days
    @JsonIgnore
    public int getMaxBorrowDays() {
        return creditScore > 50 ? 7 : 3;
    }
}
