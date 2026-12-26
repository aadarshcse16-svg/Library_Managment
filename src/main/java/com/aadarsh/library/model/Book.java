package com.aadarsh.library.model;
import jakarta.persistence.*;
@Entity @Table(name="books")
public class Book {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
  String isbn, title, author;
  public Book(){}
  public Book(String isbn, String title, String author){this.isbn=isbn; this.title=title; this.author=author;}
  public Long getId(){return id;} public String getIsbn(){return isbn;}
  public String getTitle(){return title;} public String getAuthor(){return author;}
}
