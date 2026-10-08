package com.libra.libraryService.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "Library")
public class Library {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Library_Id")
	private Long libraryId;

	@Column(name = "Library_Name", nullable = false, length = 150)
	private String libraryName;

	
	@Column(name = "Library_Address", nullable = false, length = 255)
	private String libraryAddress;

	@Column(name = "Librarian_Id")
	private Long librarianId;

	public Library(Long libraryId, String libraryName, String libraryAddress, Long librarianId) {
		super();
    	this.libraryId = libraryId;
    	this.libraryName = libraryName;
    	this.libraryAddress = libraryAddress;
    	this.librarianId = librarianId;
	}
	
	public Library() {
		super();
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

