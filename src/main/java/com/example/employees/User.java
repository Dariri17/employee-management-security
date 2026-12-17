package com.example.employees;
import jakarta.persistence.*;
@Entity @Table(name="app_users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String username;
 @Column(nullable=false,unique=true) public String email;
 @Column(nullable=false) public String password;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) public Role role;
}
