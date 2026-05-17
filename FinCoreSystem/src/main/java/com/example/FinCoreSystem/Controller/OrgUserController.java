package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.CreateOrgUserRequestDto;
import com.example.FinCoreSystem.Dto.Response.CreateOrgUserResponseDto;
import com.example.FinCoreSystem.Dto.Response.OrgUserResponseDto;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Services.OrgUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/org-users")
@RequiredArgsConstructor
public class OrgUserController {

    private final OrgUserService orgUserService;

    @PostMapping
    public CreateOrgUserResponseDto create(@RequestBody CreateOrgUserRequestDto dto) {
        return orgUserService.createOrgUser(dto);
    }

    @GetMapping("/{userOrgId}")
    public OrgUserResponseDto getById(@PathVariable Long userOrgId) {
        return ResponseMapper.toOrgUserResponse(orgUserService.getOrgUser(userOrgId));
    }

    @GetMapping
    public List<OrgUserResponseDto> getAll(
            @RequestParam(required = false) Status userStatus,
            @RequestParam(required = false) ApproveStatus approvalStatus
    ) {
        return orgUserService.getOrgUsers(userStatus, approvalStatus).stream()
                .map(ResponseMapper::toOrgUserResponse)
                .toList();
    }

    @GetMapping("/organisation/{orgId}")
    public List<OrgUserResponseDto> getByOrganisation(@PathVariable Long orgId) {
        return orgUserService.getOrgUsersByOrganisation(orgId).stream()
                .map(ResponseMapper::toOrgUserResponse)
                .toList();
    }

    @PutMapping("/{userOrgId}/reject")
    public String reject(@PathVariable Long userOrgId) {
        orgUserService.rejectOrgUser(userOrgId);
        return "Organisation user rejected successfully";
    }

    @DeleteMapping("/{userOrgId}")
    public String delete(@PathVariable Long userOrgId) {
        orgUserService.deleteOrgUser(userOrgId);
        return "Organisation user deleted successfully";
    }
}
