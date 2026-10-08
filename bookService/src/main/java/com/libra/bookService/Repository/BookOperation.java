package com.libra.bookService.Repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.libra.bookService.Model.Book;

import jakarta.persistence.Id;

@Repository
public interface BookOperation extends JpaRepository<Book,Integer> {
	
}
