package com.example.employees;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api")
public class UserController {
 private final UserRepository users; private final RoleRepository roles; private final PasswordEncoder encoder; private final JwtEncoder jwt;
 public UserController(UserRepository users,RoleRepository roles,PasswordEncoder encoder,JwtEncoder jwt){this.users=users;this.roles=roles;this.encoder=encoder;this.jwt=jwt;}
 public record Register(@NotBlank @Size(max=80) String username,@NotBlank @Email String email,@NotBlank @Size(min=8,max=64) String password){}
 public record Login(@NotBlank String username,@NotBlank String password){}
 public record Update(@NotBlank @Email String email){}
 public record RoleRequest(@NotBlank String role){}
 public record View(Long id,String username,String email,String role,List<String> permissions){}
 private View view(User u){return new View(u.id,u.username,u.email,u.role.name,u.role.permissions.stream().map(p->p.name).sorted().toList());}
 private User find(Long id){return users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));}
 @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED) public View register(@Valid @RequestBody Register r){if(users.findByUsername(r.username()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Username exists");User u=new User();u.username=r.username();u.email=r.email();u.password=encoder.encode(r.password());u.role=roles.findByName("USER").orElseThrow();return view(users.save(u));}
 @PostMapping("/auth/login") public Map<String,String> login(@Valid @RequestBody Login r){User u=users.findByUsername(r.username()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));if(!encoder.matches(r.password(),u.password))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");Instant now=Instant.now();var claims=JwtClaimsSet.builder().subject(u.username).issuedAt(now).expiresAt(now.plusSeconds(3600)).claim("role",u.role.name).build();return Map.of("token",jwt.encode(JwtEncoderParameters.from(JwsHeader.with(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build(),claims)).getTokenValue());}
 @GetMapping("/users/me") public View me(Authentication a){return view(users.findByUsername(a.getName()).orElseThrow());}
 @PutMapping("/users/me") public View updateMe(Authentication a,@Valid @RequestBody Update r){User u=users.findByUsername(a.getName()).orElseThrow();u.email=r.email();return view(users.save(u));}
 @GetMapping("/users") public List<View> list(){return users.findAll().stream().map(this::view).toList();}
 @GetMapping("/users/{id}") public View get(@PathVariable Long id){return view(find(id));}
 @PutMapping("/users/{id}") public View update(@PathVariable Long id,@Valid @RequestBody Update r){User u=find(id);u.email=r.email();return view(users.save(u));}
 @PutMapping("/users/{id}/role") public View role(@PathVariable Long id,@Valid @RequestBody RoleRequest r){User u=find(id);if(u.username.equals("admin"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cannot change bootstrap admin");u.role=roles.findByName(r.role()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Role not found"));return view(users.save(u));}
 @DeleteMapping("/users/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){User u=find(id);if(u.username.equals("admin"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cannot delete bootstrap admin");users.delete(u);}
}
