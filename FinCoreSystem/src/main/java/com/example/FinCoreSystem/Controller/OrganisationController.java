package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.OrganisationRequestDto;
import com.example.FinCoreSystem.Dto.Response.OrganisationResponseDto;
import com.example.FinCoreSystem.Enum.ApproveStatus;
import com.example.FinCoreSystem.Enum.Status;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Services.OrganisationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/organisations")
@RequiredArgsConstructor
public class OrganisationController {

    private final OrganisationService organisationService;

    @PostMapping
    public OrganisationResponseDto create(@RequestBody OrganisationRequestDto dto) {
        return ResponseMapper.toOrganisationResponse(organisationService.createOrganisation(dto));
    }

    @GetMapping("/{orgId}")
    public OrganisationResponseDto getById(@PathVariable Long orgId) {
        return ResponseMapper.toOrganisationResponse(organisationService.getOrganisation(orgId));
    }

    @GetMapping
    public List<OrganisationResponseDto> getAll(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) ApproveStatus approvalStatus
    ) {
        return organisationService.getOrganisations(status, approvalStatus).stream()
                .map(ResponseMapper::toOrganisationResponse)
                .toList();
    }

    @PutMapping("/{orgId}")
    public OrganisationResponseDto update(@PathVariable Long orgId, @RequestBody OrganisationRequestDto dto) {
        return ResponseMapper.toOrganisationResponse(organisationService.updateOrganisation(orgId, dto));
    }

    @PutMapping("/{orgId}/activate")
    public String activate(@PathVariable Long orgId) {
        organisationService.activateOrganisation(orgId);
        return "Organisation activated successfully";
    }

    @PutMapping("/{orgId}/block")
    public String block(@PathVariable Long orgId) {
        organisationService.blockOrganisation(orgId);
        return "Organisation blocked successfully";
    }

    @DeleteMapping("/{orgId}")
    public String delete(@PathVariable Long orgId) {
        organisationService.deleteOrganisation(orgId);
        return "Organisation deleted successfully";
    }
}
