package com.libra.bookService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "book-service", url = "http://localhost:8082")
public interface BookClient {

//    @GetMapping("/books/{bookId}")
//    BookDto getBookById(@PathVariable Long bookId);
}
