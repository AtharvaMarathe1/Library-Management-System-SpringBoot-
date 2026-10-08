package com.libra.libraryService.Model;

import jakarta.persistence.Entity;


public class LibraryCreateRequest {
	
	
	private String libraryName;

	
	private String libraryAddress;

	public String getLibraryName() {
    	return libraryName;
	}

	public void setLibraryName(String libraryName) {
    	this.libraryName = libraryName;
	}

	public String getLibraryAddress() {
    	return libraryAddress;
	}

	public void setLibraryAddress(String libraryAddress) {
    	this.libraryAddress = libraryAddress;
	}
}

