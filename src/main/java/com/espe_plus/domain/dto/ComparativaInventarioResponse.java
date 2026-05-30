package com.espe_plus.domain.dto;

public record ComparativaInventarioResponse(
        InventarioResponse imperativo,
        InventarioResponse funcional
) {
}
