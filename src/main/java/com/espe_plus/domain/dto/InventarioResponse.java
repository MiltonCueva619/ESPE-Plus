package com.espe_plus.domain.dto;

import java.util.List;

public record InventarioResponse(
        String paradigma,
        String resumenAi,
        List<CategoriaInventarioResponse> categorias
) {
}
