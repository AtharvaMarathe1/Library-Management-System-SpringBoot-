package com.libra.libraryService.Model;

public class LibraryResponse {
	private Long libraryId;
	private String libraryName;
	private String libraryAddress;
	private Long librarianId;

	public LibraryResponse() {
	}

	public LibraryResponse(Long libraryId, String libraryName, String libraryAddress, Long librarianId) {
    	this.libraryId = libraryId;
    	this.libraryName = libraryName;
    	this.libraryAddress = libraryAddress;
    	this.librarianId = librarianId;
	}

	public Long getLibraryId() {
    	return libraryId;
	}

	public void setLibraryId(Long libraryId) {
    	this.libraryId = libraryId;
	}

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

