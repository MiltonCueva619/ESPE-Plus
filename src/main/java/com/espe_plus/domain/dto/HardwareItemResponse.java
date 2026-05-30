package com.espe_plus.domain.dto;

import com.espe_plus.persistence.enums.HardwareCategoria;
import com.espe_plus.persistence.enums.HardwareEstado;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HardwareItemResponse(
        Long id,
        String modelo,
        HardwareCategoria categoria,
        BigDecimal precio,
        LocalDate fechaCompra,
        HardwareEstado estado
) {
}
