package com.chubb.claims.exposure;

import com.chubb.claims.exposure.dto.ExposureSummary;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/exposure")
public class ExposureController {

	private final ExposureService exposureService;

	public ExposureController(ExposureService exposureService) {
		this.exposureService = exposureService;
	}

	@GetMapping("/summary")
	public ExposureSummary summary() {
		return exposureService.summary();
	}
}
