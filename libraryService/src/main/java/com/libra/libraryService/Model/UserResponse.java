package com.libra.libraryService.Model;

public class UserResponse {
	private Long userId;
	private String userName;
	private String address;
	private String email;
	private String phoneNumber;
	private String role;
	private Long libraryId;

	public Long getUserId() {
    	return userId;
	}

	public void setUserId(Long userId) {
    	this.userId = userId;
	}

	public String getUserName() {
    	return userName;
	}

	public void setUserName(String userName) {
    	this.userName = userName;
	}

	public String getAddress() {
    	return address;
	}

	public void setAddress(String address) {
    	this.address = address;
	}

	public String getEmail() {
    	return email;
	}

	public void setEmail(String email) {
    	this.email = email;
	}

	public String getPhoneNumber() {
    	return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
    	this.phoneNumber = phoneNumber;
	}

	public String getRole() {
    	return role;
	}

	public void setRole(String role) {
    	this.role = role;
	}

	public Long getLibraryId() {
    	return libraryId;
	}

	public void setLibraryId(Long libraryId) {
    	this.libraryId = libraryId;
	}
}