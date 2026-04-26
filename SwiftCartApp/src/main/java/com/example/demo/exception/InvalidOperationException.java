package com.example.demo.exception;

public class InvalidOperationException extends RuntimeException {
   
	public InvalidOperationException(String msg)
	{
		super(msg);
	}
}
