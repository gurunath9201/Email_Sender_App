package com.fullstack.controller;

import org.springframework.http.HttpStatus;

public class CustomResponse {
	private String message;
	private HttpStatus httpStatus;
	private boolean success=false;
	
	public CustomResponse() {
		// TODO Auto-generated constructor stub
	}
	
	public CustomResponse(String message, HttpStatus httpStatus, boolean success) {
		super();
		this.message = message;
		this.httpStatus = httpStatus;
		this.success = success;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public HttpStatus getHttpStatus() {
		return httpStatus;
	}

	public void setHttpStatus(HttpStatus httpStatus) {
		this.httpStatus = httpStatus;
	}

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	@Override
	public String toString() {
		return "CustomResponse [message=" + message + ", httpStatus=" + httpStatus + ", success=" + success + "]";
	}
	
}
