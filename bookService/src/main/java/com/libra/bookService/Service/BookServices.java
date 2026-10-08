package com.libra.bookService.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.libra.bookService.Exception.BookException;
import com.libra.bookService.Model.Book;
import com.libra.bookService.Repository.BookOperation;




@Service
public class BookServices {
	
	
	@Autowired
	public BookOperation bo;
	

//	 public BookServices(BookOperation bo) {  // constructor injection
//	        this.bo = bo;
//	    }

	
	public Book insertbook(Book b) {
		
		return bo.save(b);
	}
	
	public List<Book> finadallbooks(){
		
		return bo.findAll();
//		return {};
	}
	
	public Book findbookbybid(int bid) {
		return bo.findById(bid).orElseThrow(()->new BookException("Book Not Found with the id provided by dumb user."));
	}
	
	public Book updatebook(Book b) {
		findbookbybid(b.getBookid());
		return bo.save(b);
	}
	
	public void deletebookbyid(int bid) {
		bo.deleteById(bid);
	}
	
//	public void decrementbookquantity(int bid) {
//		
//	}
	
	
	
	
	

}
