package com.libra.bookService.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Book {
	
	
	@Id
	@GeneratedValue(strategy= GenerationType.IDENTITY)
	private int bookid;
	private String name;
	private String author;
	private String description;
	private String imgURL;
	private String category;
	private int libraryid;
	private int quantity;
	
	
	
	
	
	public int getQuantity() {
		return quantity;
	}
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	public int getBookid() {
		return bookid;
	}
	public void setBookid(int bookid) {
		this.bookid = bookid;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getAuthor() {
		return author;
	}
	public void setAuthor(String author) {
		this.author = author;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getImgURL() {
		return imgURL;
	}
	public void setImgURL(String imgURL) {
		this.imgURL = imgURL;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public Book() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Book( String name, String author, String description, String imgURL, String category,
			int libraryid, int quantity) {
		super();
//		this.bookid = bookid;
		this.name = name;
		this.author = author;
		this.description = description;
		this.imgURL = imgURL;
		this.category = category;
		this.libraryid = libraryid;
		this.quantity = quantity;
	}
	public int getLibraryid() {
		return libraryid;
	}
	public void setLibraryid(int libraryid) {
		this.libraryid = libraryid;
	}
//	@Override
//	public String toString() {
//		return "Book [bookid=" + bookid + ", name=" + name + ", author=" + author + ", description=" + description
//				+ ", imgURL=" + imgURL + ", category=" + category + ", libraryid=" + libraryid + "]";
//	}
	@Override
	public String toString() {
		return "Book [bookid=" + bookid + ", name=" + name + ", author=" + author + ", description=" + description
				+ ", imgURL=" + imgURL + ", category=" + category + ", libraryid=" + libraryid + ", quantity="
				+ quantity + "]";
	}
//	public Object map(Object object) {
//		// TODO Auto-generated method stub
//		return null;
//	}
	
	
	
	
	

}
