package com.libra.libraryService.Model;

import java.util.List;

public class PagedUserResponse {
	private List<UserResponse> content;
	private int page;
	private int size;
	private long totalElements;
	private int totalPages;

	public List<UserResponse> getContent() {
    	return content;
	}

	public void setContent(List<UserResponse> content) {
    	this.content = content;
	}

	public int getPage() {
    	return page;
	}

	public void setPage(int page) {
    	this.page = page;
	}

	public int getSize() {
    	return size;
	}

	public void setSize(int size) {
    	this.size = size;
	}

	public long getTotalElements() {
    	return totalElements;
	}

	public void setTotalElements(long totalElements) {
    	this.totalElements = totalElements;
	}

	public int getTotalPages() {
    	return totalPages;
	}

	public void setTotalPages(int totalPages) {
    	this.totalPages = totalPages;
	}
}