package com.project.userprofileservice.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="user")
public class User {

    @Id
    @Column(nullable = false, unique = true)
    private String userid = UUID.randomUUID().toString();

    private String id = UUID.randomUUID().toString();

    @Column(unique = true)
    private String username;

    private String firstname;
    private String lastname;

    private String email;
    private String password;

    private String address;
    private String phone;

    private String country;
    private Integer age;   

    private String role;

    private LocalDateTime createdDate = LocalDateTime.now();

    public String getUserid() { return userid; }
    public void setUserid(String userid) { this.userid = userid; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFirstname() { return firstname; }
    public void setFirstname(String firstname) { this.firstname = firstname; }

    public String getLastname() { return lastname; }
    public void setLastname(String lastname) { this.lastname = lastname; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Integer getAge() {return age;}
    public void setAge(int age) { this.age = age; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getCreatedDate() { return createdDate; }
}