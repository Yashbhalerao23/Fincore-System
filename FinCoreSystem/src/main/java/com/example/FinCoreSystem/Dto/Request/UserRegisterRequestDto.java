package com.example.FinCoreSystem.Dto.Request;

import com.example.FinCoreSystem.Enum.UserType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserRegisterRequestDto {

   @NotBlank(message = "first name is required")
   private String firstname;

   @NotBlank(message = "lastname is required")
   private String lastname;

   @Pattern(
           regexp = "^[6-9]\\d{9}$",
           message = "Invalid phone number"
   )
   private String PhoneNo;

   @Email(message = "invalid email")
   @NotBlank(message = "email is required")
   private String email;

   @Size(min = 8, message = "Password must be at least 8 characters")
   private String password;

   @Enumerated(EnumType.STRING)
   private UserType userType;

   // Only required when userType = ORGANISATION
   private String orgName;
   private String industry;
}
