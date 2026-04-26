package com.example.demo.exception;

public class InsufficientStockException extends RuntimeException{
  public InsufficientStockException(String msg)
  {
	  super(msg);
  }
}
