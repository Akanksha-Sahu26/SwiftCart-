package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.request.UpdateUserRequestDTO;
import com.example.demo.dto.request.UserRequestDTO;
import com.example.demo.dto.response.ApiResponseDTO;
import com.example.demo.dto.response.UserResponseDTO;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {
   private UserService service;
   
   @Autowired
   public UserController(UserService service)
   {
	   this.service=service;
   }
   @PostMapping("/register")
   public ResponseEntity<ApiResponseDTO<UserResponseDTO>>  createUser(@Valid @RequestBody UserRequestDTO userRequest)
   {
	   UserResponseDTO user;
	   if(userRequest.getRole()!=null && userRequest.getRole().equals("ROLE_ADMIN"))
	   {
		   user=service.createAdmin(userRequest);
	   }else {
		   user=service.createUser(userRequest);
	}
	   
	   ApiResponseDTO< UserResponseDTO> obj = ApiResponseDTO.success("User created successfully",user);
	   return new ResponseEntity<>(obj,HttpStatus.CREATED);
   }
   @GetMapping("/{id}")
   public ResponseEntity<ApiResponseDTO<UserResponseDTO>>  getUserById(@PathVariable  Long id)
   {
	   UserResponseDTO user=service.getUserById(id);
	   ApiResponseDTO< UserResponseDTO> obj = ApiResponseDTO.success(user);
	   return ResponseEntity.ok(obj);
   }
   
   @GetMapping("/email/{email}")
   public ResponseEntity<ApiResponseDTO<UserResponseDTO>>  getUserByEmail(@PathVariable  String email)
   {
	   UserResponseDTO user=service.getUserByEmail(email);
	   ApiResponseDTO< UserResponseDTO> obj = ApiResponseDTO.success(user);
	   return ResponseEntity.ok(obj);
   }
   
   @GetMapping()
   public ResponseEntity<ApiResponseDTO<List<UserResponseDTO>>>  getAllUsers()
   {
	   List<UserResponseDTO> users=service.getAllUsers();
	   ApiResponseDTO< List<UserResponseDTO>> obj = ApiResponseDTO.success(users);
	   return ResponseEntity.ok(obj);
   }
   
   @GetMapping("/active")
   public ResponseEntity<ApiResponseDTO<List<UserResponseDTO>>>  getActiveUsers()
   {
	   List<UserResponseDTO> users=service.getActiveUsers();
	   ApiResponseDTO< List<UserResponseDTO>> obj = ApiResponseDTO.success(users);
	   return ResponseEntity.ok(obj);
   }
   
   @PutMapping("/{id}")
   public ResponseEntity<ApiResponseDTO<UserResponseDTO>>  updateUser(@PathVariable Long id ,@Valid @RequestBody UpdateUserRequestDTO userRequest)
   {
	   UserResponseDTO user=service.updateUser(id, userRequest);
	   ApiResponseDTO< UserResponseDTO> obj = ApiResponseDTO.success("User updated successfully",user);
	   return ResponseEntity.ok(obj);
   }
   
   @PatchMapping("/{id}/activate")
   public ResponseEntity<ApiResponseDTO<Void>>  activateUser(@PathVariable Long id)
   {
	  service.activateUser(id);
	   ApiResponseDTO<Void> obj = ApiResponseDTO.success("User activated successfully");
	   return ResponseEntity.ok(obj);
   }
   
   @PatchMapping("/{id}/deactivate")
   public ResponseEntity<ApiResponseDTO<Void>>  deActivateUser(@PathVariable Long id)
   {
	  service.deActivateUser(id);
	   ApiResponseDTO<Void> obj = ApiResponseDTO.success("User de-activated successfully");
	   return ResponseEntity.ok(obj);
   }
   @GetMapping("/search")
   public ResponseEntity<ApiResponseDTO<List<UserResponseDTO>>>  searchUsers(@RequestParam  String keyword)
   {
	   List<UserResponseDTO> users=service.searchUser(keyword);
	   ApiResponseDTO< List<UserResponseDTO>> obj = ApiResponseDTO.success(users);
	   return ResponseEntity.ok(obj);
   }
   
   @GetMapping("/check-email")
   public ResponseEntity<ApiResponseDTO<Boolean>>  checkEmailExists(@RequestParam String email)
   {
	   Boolean res=service.existsByEmail(email);
	   ApiResponseDTO<Boolean> obj = ApiResponseDTO.success(res?"Email already exists":"Email does not exists");
	   return ResponseEntity.ok(obj);
   }
}
