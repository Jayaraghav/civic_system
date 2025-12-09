package com.visioners.civic.textcomplaint.controller;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.textcomplaint.dto.TextComplaintRequest;
import com.visioners.civic.textcomplaint.dto.TextComplaintResponse;
import com.visioners.civic.textcomplaint.service.TextComplaintService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controller for text-based complaint submissions
 * Provides a simple endpoint for users to raise complaints using only text description and location
 */
@RestController
@RequestMapping("/api/text-complaints")
@PreAuthorize("hasRole('USER')")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
@Slf4j
public class TextComplaintController {

    private final TextComplaintService textComplaintService;

    /**
     * POST /api/text-complaints
     * Endpoint for raising text-based complaints
     * 
     * @param request Text complaint details including description, location, and optional category/subcategory
     * @param principal Authenticated user principal
     * @return TextComplaintResponse with complaint details and status
     * @throws IOException 
     */
    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<TextComplaintResponse> raiseTextComplaint(
            @Valid @RequestBody TextComplaintRequest request,
            @AuthenticationPrincipal UserPrincipal principal) throws IOException {

        log.info("Request to raise text complaint by user: {}", principal.getUsername());
        log.debug("Text complaint details - Description length: {}, Block: {}, District: {}, Category: {}, SubCategory: {}", 
                request.description().length(), request.block(), request.district(), request.category(), request.subcategory());

        TextComplaintResponse response = textComplaintService.raiseTextComplaint(request, principal);

        log.info("Text complaint successfully created with ID: {} and WebSocket notification triggered", response.complaintId());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}