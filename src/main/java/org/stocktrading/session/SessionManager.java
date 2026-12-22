package org.stocktrading.session;

import org.stocktrading.models.User;

public class SessionManager {
    private User currentUser;

    public void startSession(User user)
    {
        this.currentUser = user;
    }

    public void endSession() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
