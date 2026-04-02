package com.financegov.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.financegov.dto.SubsidyApplicationRequest;
import com.financegov.dto.SubsidyApplicationResponse;
import com.financegov.service.SubsidyApplicationService;

@RestController
@RequestMapping("/applications")
public class SubsidyApplicationController {

	private  SubsidyApplicationService service;
	SubsidyApplicationController(SubsidyApplicationService service){
		this.service=service;
	}
	@PostMapping("/save")
	public ResponseEntity<SubsidyApplicationResponse> createApplication(
			@RequestBody SubsidyApplicationRequest request) {
		SubsidyApplicationResponse response = service.saveApplication(request);
		return ResponseEntity.ok(response);
	}

	// Fetch applications by program
	@GetMapping("/fetchByProgram/{programId}")
	public ResponseEntity<List<SubsidyApplicationResponse>> getApplicationsByProgram(@PathVariable Long programId) {
		List<SubsidyApplicationResponse> responses = service.getApplicationsByEntity(programId);
		return ResponseEntity.ok(responses);
	}

	@PutMapping("/approve/{id}")
	public ResponseEntity<SubsidyApplicationResponse> approveApplication(@PathVariable Long id) {
		SubsidyApplicationResponse response = service.approveApplication(id);
		return ResponseEntity.ok(response);
	}

	@PutMapping("/reject/{id}")
	public ResponseEntity<SubsidyApplicationResponse> rejectApplication(@PathVariable Long id) {
		SubsidyApplicationResponse response = service.rejectApplication(id);
		return ResponseEntity.ok(response);
	}
}
