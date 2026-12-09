package com.caue.testforstudy.service;

import com.caue.testforstudy.dto.UserRequestDto;
import com.caue.testforstudy.dto.UserResponseDto;
import com.caue.testforstudy.entity.User;
import com.caue.testforstudy.entitymapper.UserMapper;
import com.caue.testforstudy.exceptions.UserAlreadyExistsException;
import com.caue.testforstudy.exceptions.UserNotFoundException;
import com.caue.testforstudy.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponseDto findById(Long id) throws InterruptedException {

        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User don't exist"));

        Thread.sleep(5000);

        return UserMapper.forResponse(user);
    }
    public UserResponseDto save(UserRequestDto userRequestDto){
        User user = UserMapper.forEntity(userRequestDto);

        if (userRepository.existsByEmail(userRequestDto.email())){
            throw new UserAlreadyExistsException("Email already exists");
        }

        User saved = userRepository.save(user);

        return UserMapper.forResponse(saved);
    }

    @Transactional
    public UserResponseDto update(Long id, UserRequestDto userRequestDto){

        User user1 = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User don't exist"));

        user1.setName(userRequestDto.name());

        user1.setEmail(userRequestDto.email());

        User save = userRepository.save(user1);

        return UserMapper.forResponse(save);

    }

    public void deleteById(Long id){

        if (id <= 0){
            throw new IllegalArgumentException("Id cannot be 0 or less than");
        }
        userRepository.findById(id).orElseThrow(()-> new UserNotFoundException("User don't exist"));

        userRepository.deleteById(id);
    }
}
