package com.visioners.civic.ngo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.ngo.dto.NGOComplaintDTO;
import com.visioners.civic.ngo.service.NGOComplaintService;

import lombok.RequiredArgsConstructor;

@RestController
@PreAuthorize("hasRole('OFFICER')")
@RequestMapping("/api/ngo/officer/complaints")
@RequiredArgsConstructor
public class NGOCtrl {

    private final NGOComplaintService complaintService;

    @GetMapping("/{complaintId}")
    public ResponseEntity<NGOComplaintDTO> getComplaintDetail(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String complaintId) {

        NGOComplaintDTO complaint = complaintService.getComplaintDetail(principal, complaintId);
        return ResponseEntity.ok(complaint);
    }

}
