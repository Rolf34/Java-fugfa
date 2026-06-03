package com.agrobunbug;

import java.io.Serializable;
import java.time.LocalDateTime;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final UserIdentifier identifier;
    private final String password;
    private transient boolean loggedIn;  // transient - не серіалізується
    private transient LocalDateTime lastLoginDate;  // transient - не серіалізується

    public User(int id, String name, String password) {
        this.identifier = new UserIdentifier(id, name);
        this.password = password;
        this.loggedIn = false;
        this.lastLoginDate = null;
    }

    public UserIdentifier getIdentifier() { 
        return identifier; 
    }
    
    public int getId() { 
        return identifier.getId(); 
    }
    
    public String getName() { 
        return identifier.getName(); 
    }
    
    public String getPassword() { 
        return password; 
    }

    public boolean isLoggedIn() { 
        return loggedIn; 
    }
    
    public void setLoggedIn(boolean loggedIn) { 
        this.loggedIn = loggedIn; 
    }

    public LocalDateTime getLastLoginDate() { 
        return lastLoginDate; 
    }
    
    public void setLastLoginDate(LocalDateTime lastLoginDate) { 
        this.lastLoginDate = lastLoginDate; 
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", loggedIn=" + loggedIn +
                ", lastLoginDate=" + lastLoginDate +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof User)) return false;
        User other = (User) obj;
        return this.getName().equals(other.getName());
    }

    @Override
    public int hashCode() {
        return getName().hashCode();
    }
}
