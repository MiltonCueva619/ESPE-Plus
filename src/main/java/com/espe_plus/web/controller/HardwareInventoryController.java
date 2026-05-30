package com.espe_plus.web.controller;

import com.espe_plus.domain.dto.ComparativaInventarioResponse;
import com.espe_plus.domain.service.HardwareInventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hardware/inventario")
public class HardwareInventoryController {
    private final HardwareInventoryService hardwareInventoryService;

    public HardwareInventoryController(HardwareInventoryService hardwareInventoryService) {
        this.hardwareInventoryService = hardwareInventoryService;
    }

    @GetMapping("/comparativa")
    public ComparativaInventarioResponse obtenerComparativa() {
        return hardwareInventoryService.generarComparativa();
    }
}
