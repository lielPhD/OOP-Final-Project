package services;

import users.User;

import java.util.List;
import java.util.Scanner;

public class AuthPage {
    private List<User> users;
    private LogIn logIn;
    private SignIn signIn;
    private Scanner scanner;

    public AuthPage(List<User> users) {
        this.users = users;
        this.logIn = new LogIn(users);
        this.signIn = new SignIn(users);
        this.scanner = new Scanner(System.in);
    }

    public User showAuthMenu() {
        // TODO: Display Log In / Sign In / Exit options and handle user choice
        return null;
    }

    public void launchUserInterface(User user) {
        // TODO: Invoke interface according to user's account type (Admin, Faculty, Student)
    }
}
