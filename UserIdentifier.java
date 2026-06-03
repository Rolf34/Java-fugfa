package com.agrobunbug;

import java.io.Serializable;

public class UserIdentifier implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final int id;
    private final String name;

    public UserIdentifier(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { 
        return id; 
    }
    
    public String getName() { 
        return name; 
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof UserIdentifier)) return false;
        UserIdentifier other = (UserIdentifier) obj;
        return this.name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return "UserIdentifier{id=" + id + ", name='" + name + "'}";
    }
}
