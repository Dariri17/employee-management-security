package com.example.employees;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class SeedData {
 @Bean CommandLineRunner seed(UserRepository users,RoleRepository roles,PermissionRepository permissions,PasswordEncoder encoder){return args->{
  Permission read=new Permission();read.name="READ_PROFILE";permissions.save(read);
  Permission manage=new Permission();manage.name="MANAGE_USERS";permissions.save(manage);
  Role user=new Role();user.name="USER";user.permissions.add(read);roles.save(user);
  Role admin=new Role();admin.name="ADMIN";admin.permissions.add(read);admin.permissions.add(manage);roles.save(admin);
  String password=System.getenv("ADMIN_PASSWORD");if(password==null||password.length()<8)throw new IllegalStateException("Set ADMIN_PASSWORD (minimum 8 characters)");
  User a=new User();a.username="admin";a.email="admin@example.test";a.password=encoder.encode(password);a.role=admin;users.save(a);
 };}
}
