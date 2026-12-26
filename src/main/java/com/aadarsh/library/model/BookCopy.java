package com.aadarsh.library.model;
import jakarta.persistence.*;
@Entity @Table(name="copies")
public class BookCopy {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
  @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="book_id") Book book;
  protected BookCopy() {}
  public BookCopy(Book book){this.book=book;}
  public Long getId(){return id;} public Book getBook(){return book;}
}
