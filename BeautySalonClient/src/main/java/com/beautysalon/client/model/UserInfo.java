
package com.beautysalon.client.model;

import java.util.List;

public class UserInfo {

    private String login;
    private List<String> roles;

    public String getLogin() {
        return login;
    }

    public List<String> getRoles() {
        return roles;
    }

    public boolean isAdmin() {
        return roles != null && roles.contains("ROLE_ADMIN");
    }
}
