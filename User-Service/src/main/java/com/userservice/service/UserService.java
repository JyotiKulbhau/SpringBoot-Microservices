package com.userservice.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.userservice.entity.User;
import com.userservice.repository.UserRepository;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;

	public User createUser(User user) {
		return userRepository.save(user);
	}

	public void deleteUser(Long id) {
		User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
		userRepository.delete(existingUser);
	}

	public User updateUser(Long id, User user) {
		User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
		existingUser.setName(user.getName());
		existingUser.setEmail(user.getEmail());
		return userRepository.save(existingUser);
	}

	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public User getUserById(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
	}

}
