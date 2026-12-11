package com.wiremit.transfers.api;

import org.springframework.http.HttpStatus;

// A request error that already has the HTTP status to return.
public class ApiException extends RuntimeException {

	private final HttpStatus status;

	public ApiException(HttpStatus status, String message) {
		super(message);
		this.status = status;
	}

	// The HTTP status the handler should send.
	public HttpStatus status() {
		return status;
	}
}
