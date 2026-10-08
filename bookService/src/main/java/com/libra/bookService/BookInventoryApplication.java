package com.libra.bookService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import com.libra.bookService.Model.Book;
import com.libra.bookService.Service.BookServices;



@SpringBootApplication
public class BookInventoryApplication {

	public static void main(String[] args) {
		ApplicationContext context=SpringApplication.run(BookInventoryApplication.class, args);
		
		BookServices  bean=context.getBean(BookServices.class);
//		BookServices bs=new BookServices();
		
		Book b=new Book();
		
//		b.setBookid(1);
		b.setAuthor("Abhishek");
		b.setCategory("Thriller");
		b.setDescription("Hello");
		b.setImgURL("abcdefghijklmnopqrstuvxyz");
		b.setLibraryid(101);
		b.setName("The life from Experiences");
		b.setQuantity(10);
		
		
		
//		System.out.println(bean.insertbook(b));
		
		
	}

}
