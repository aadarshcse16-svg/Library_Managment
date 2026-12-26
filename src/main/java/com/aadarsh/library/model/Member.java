package com.aadarsh.library.model;
import jakarta.persistence.*;
@Entity @Table(name="members")
public class Member {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
  String name, email, password, role;
  protected Member() {}
  public Member(String name, String email, String password, String role) {
    this.name=name; this.email=email; this.password=password; this.role=role; }
  public Long getId(){return id;} public String getEmail(){return email;}
  public String getPassword(){return password;} public String getRole(){return role;}
}
