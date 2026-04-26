package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.request.UpdateUserRequestDTO;
import com.example.demo.dto.request.UserRequestDTO;
import com.example.demo.dto.response.UserResponseDTO;

import jakarta.validation.Valid;

public interface UserService {
	UserResponseDTO createUser(UserRequestDTO userRequestDTO);
	UserResponseDTO getUserById(Long id);
	UserResponseDTO getUserByEmail(String email);
	List<UserResponseDTO> getAllUsers();
	List<UserResponseDTO> getActiveUsers();
	UserResponseDTO updateUser(Long id,UpdateUserRequestDTO userRequestDTO);
	void activateUser(Long id);
	void deActivateUser(Long id);
	List<UserResponseDTO> searchUser(String keyword);
	boolean existsByEmail(String email);
	UserResponseDTO createAdmin( UserRequestDTO userRequest);
}
