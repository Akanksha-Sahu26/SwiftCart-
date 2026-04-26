package com.example.demo.dto.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponseDTO<T> {
	private boolean success;
	private String message;
	private LocalDateTime timestamp;
	// Generic is used to set the data type of an at runtime
	private T data;
    
	public static <T>  ApiResponseDTO<T> success(String msg,T data)
	{
		return ApiResponseDTO.<T>builder()
				.success(true)
				.message(msg)
				.data(data)
				.timestamp(LocalDateTime.now())
				.build();
	}
	
	public static <T>  ApiResponseDTO<T> success(String msg)
	{
		return ApiResponseDTO.<T>builder()
				.success(true)
				.message(msg)
				.timestamp(LocalDateTime.now())
				.build();
	}
	
	public static <T>  ApiResponseDTO<T> success(T data)
	{
		return ApiResponseDTO.<T>builder()
				.success(true)
				.data(data)
				.timestamp(LocalDateTime.now())
				.build();
	}
}
