package com.caue.testforstudy.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequestDto (@NotBlank(message = "Name cannot be null or empty") String name, @Email (message = "Email cannot be null") @NotBlank String email){
}
