package com.libra.libraryService.Model;



public class LibraryUpdateRequest {
	
	private String libraryName;

	
	private String libraryAddress;

	private Long librarianId;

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

	public Long getLibrarianId() {
    	return librarianId;
	}

	public void setLibrarianId(Long librarianId) {
    	this.librarianId = librarianId;
	}
}

