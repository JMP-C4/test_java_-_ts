package com.pos.inventario.controller;

import com.pos.inventario.dto.dashboard.DashboardResponse;
import com.pos.inventario.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

	private final DashboardService dashboardService;

	@GetMapping
	public DashboardResponse resumen() {
		return dashboardService.resumen();
	}
}
