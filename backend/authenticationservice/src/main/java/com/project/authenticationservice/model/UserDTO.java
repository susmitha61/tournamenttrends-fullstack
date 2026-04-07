package com.project.authenticationservice.model;

public class UserDTO {

    private String userid;
    private String username;
    private String email;
    private String password;
    private String role;
    private String action;

    public String getUserid() { return userid; }
    public void setUserid(String userid) { this.userid = userid; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
}