package com.libra.circulationService.Model;

import java.time.LocalDate;

import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class BorrowBook {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long borrowedBookId;
	private Long bookcopyid;
	private Long userid;
	private LocalDate issueddate;
	private LocalDate returndate;
	
	@Enumerated(EnumType.STRING)
    private BorrowStatus status;

	public Long getBorrowedBookId() {
		return borrowedBookId;
	}

	public void setBorrowedBookId(Long borrowedBookId) {
		this.borrowedBookId = borrowedBookId;
	}

	public Long getBookcopyid() {
		return bookcopyid;
	}

	public void setBookcopyid(Long bookcopyid) {
		this.bookcopyid = bookcopyid;
	}

	public Long getUserid() {
		return userid;
	}

	public void setUserid(Long userid) {
		this.userid = userid;
	}

	public LocalDate getIssueddate() {
		return issueddate;
	}

	public void setIssueddate(LocalDate issueddate) {
		this.issueddate = issueddate;
	}

	public LocalDate getReturndate() {
		return returndate;
	}

	public void setReturndate(LocalDate returndate) {
		this.returndate = returndate;
	}

	public BorrowStatus getStatus() {
		return status;
	}

	public void setStatus(BorrowStatus status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "BorrowBook [borrowedBookId=" + borrowedBookId + ", bookcopyid=" + bookcopyid + ", userid=" + userid
				+ ", issueddate=" + issueddate + ", returndate=" + returndate + ", status=" + status + "]";
	}

	public BorrowBook(Long borrowedBookId, Long bookcopyid, Long userid, LocalDate issueddate, LocalDate returndate,
			BorrowStatus status) {
		super();
		this.borrowedBookId = borrowedBookId;
		this.bookcopyid = bookcopyid;
		this.userid = userid;
		this.issueddate = issueddate;
		this.returndate = returndate;
		this.status = status;
	}

	public BorrowBook() {
		super();
	}

	

}
