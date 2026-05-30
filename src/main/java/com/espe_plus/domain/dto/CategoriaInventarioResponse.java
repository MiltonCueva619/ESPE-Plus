package com.espe_plus.domain.dto;

import com.espe_plus.persistence.enums.HardwareCategoria;

import java.math.BigDecimal;

public record CategoriaInventarioResponse(
        HardwareCategoria categoria,
        long cantidad,
        BigDecimal valorTotal,
        BigDecimal precioPromedio,
        HardwareItemResponse equipoMasCaro
) {
}
