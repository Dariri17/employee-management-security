package com.example.employees;
import jakarta.persistence.*;
@Entity @Table(name="permissions")
public class Permission {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String name;
}
