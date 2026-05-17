package com.example.FinCoreSystem.Dto.Response;

import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrganisationResponseDto {
    private Long id;
    private String orgName;
    private String industry;
    private Status status;
    private ApproveStatus approvalStatus;
    private LocalDateTime createdAt;
}
