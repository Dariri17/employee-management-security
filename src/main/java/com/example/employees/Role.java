package com.example.employees;
import jakarta.persistence.*;
import java.util.*;
@Entity @Table(name="roles")
public class Role {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String name;
 @ManyToMany(fetch=FetchType.EAGER) public Set<Permission> permissions=new HashSet<>();
}
