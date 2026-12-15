package com.libra.bookService.Controller;

import java.util.List;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.libra.bookService.Exception.BookException;
import com.libra.bookService.Model.Book;
import com.libra.bookService.Service.BookServices;







@RestController
@RequestMapping("/emp")
public class Book_Controller {
	@Autowired
	private BookServices bs;
	
	@PostMapping("/insert")
	public Book m1(@RequestBody Book b) {
		return bs.insertbook(b);
	}
	
	@GetMapping("/find")
	public List<Book> m2(){
		return bs.finadallbooks();
	}
	
	
	
	

@GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable("id") int id) {
        Book book = bs.findbookbybid(id);
        return ResponseEntity.ok(book);
    }

	
	

@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteBook(@PathVariable("id") int id) {
    try {
        bs.findbookbybid(id);
    } catch (BookException ex) {
        return ResponseEntity.notFound().build();
    }
    bs.deletebookbyid(id);
    return ResponseEntity.noContent().build();
}
@PutMapping
public ResponseEntity<Book> updateBook(@RequestBody Book book) {
//    if (book.getBookid() <= 0) {
//        return ResponseEntity.badRequest().build();
//    }
    try {
        Book updated = bs.updatebook(book);
        return ResponseEntity.ok(updated);
    } catch (BookException ex) {
        return ResponseEntity.notFound().build();
    }
}


	
	

	    

//	    @PutMapping("/{id}")
//	    public ResponseEntity<Book> updateBook(
//	            @PathVariable("id") int id,
//	            @RequestBody Book book
//	    ) {
//	        // Ensure path id and body id match (avoid accidental updates)
//	        if (book.getBookid() == 0) {
//	            book.setBookid(id);
//	        } else if (book.getBookid() != id) {
//	            return ResponseEntity.badRequest().build(); // 400
//	        }
//
//	        try {
//	            Book updated = bs.updatebook(book);
//	            return ResponseEntity.ok(updated); // 200
//	        } catch (BookException ex) {
//	            return ResponseEntity.notFound().build(); // 404
//	        }
//	    }
	
}
