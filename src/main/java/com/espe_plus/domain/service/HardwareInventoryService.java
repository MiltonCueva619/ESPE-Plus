package com.espe_plus.domain.service;

import com.espe_plus.domain.dto.CategoriaInventarioResponse;
import com.espe_plus.domain.dto.ComparativaInventarioResponse;
import com.espe_plus.domain.dto.HardwareItemResponse;
import com.espe_plus.domain.dto.InventarioResponse;
import com.espe_plus.persistence.HardwareEntity;
import com.espe_plus.persistence.enums.HardwareCategoria;
import com.espe_plus.persistence.enums.HardwareEstado;
import com.espe_plus.persistence.repository.HardwareRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class HardwareInventoryService {
    private static final int ANIOS_RECIENTES = 5;

    private final HardwareRepository hardwareRepository;
    private final ESPEPlusAIService aiService;

    public HardwareInventoryService(HardwareRepository hardwareRepository, ESPEPlusAIService aiService) {
        this.hardwareRepository = hardwareRepository;
        this.aiService = aiService;
    }

    public ComparativaInventarioResponse generarComparativa() {
        List<HardwareEntity> hardware = hardwareRepository.findAll();

        return new ComparativaInventarioResponse(
                generarReporteImperativo(hardware),
                generarReporteFuncional(hardware)
        );
    }

    public InventarioResponse generarReporteImperativo(List<HardwareEntity> hardware) {
        LocalDate fechaLimite = LocalDate.now().minusYears(ANIOS_RECIENTES);
        Map<HardwareCategoria, BigDecimal> totales = new EnumMap<>(HardwareCategoria.class);
        Map<HardwareCategoria, Long> cantidades = new EnumMap<>(HardwareCategoria.class);
        Map<HardwareCategoria, HardwareEntity> masCaros = new EnumMap<>(HardwareCategoria.class);

        for (HardwareEntity equipo : hardware) {
            if (equipo.getEstado() == HardwareEstado.ACTIVO
                    && !equipo.getFechaCompra().isBefore(fechaLimite)) {
                HardwareCategoria categoria = equipo.getCategoria();

                BigDecimal totalActual = totales.getOrDefault(categoria, BigDecimal.ZERO);
                totales.put(categoria, totalActual.add(equipo.getPrecio()));

                Long cantidadActual = cantidades.getOrDefault(categoria, 0L);
                cantidades.put(categoria, cantidadActual + 1);

                HardwareEntity equipoMasCaroActual = masCaros.get(categoria);
                if (equipoMasCaroActual == null
                        || equipo.getPrecio().compareTo(equipoMasCaroActual.getPrecio()) > 0) {
                    masCaros.put(categoria, equipo);
                }
            }
        }

        List<CategoriaInventarioResponse> categorias = new ArrayList<>();
        for (HardwareCategoria categoria : HardwareCategoria.values()) {
            Long cantidad = cantidades.get(categoria);
            if (cantidad != null && cantidad > 0) {
                BigDecimal valorTotal = totales.get(categoria);
                BigDecimal precioPromedio = valorTotal.divide(
                        BigDecimal.valueOf(cantidad),
                        2,
                        RoundingMode.HALF_UP
                );

                categorias.add(new CategoriaInventarioResponse(
                        categoria,
                        cantidad,
                        valorTotal,
                        precioPromedio,
                        toItemResponse(masCaros.get(categoria))
                ));
            }
        }

        return new InventarioResponse(
                "Imperativo",
                generarResumenAi(categorias),
                categorias
        );
    }

    public InventarioResponse generarReporteFuncional(List<HardwareEntity> hardware) {
        LocalDate fechaLimite = LocalDate.now().minusYears(ANIOS_RECIENTES);

        Map<HardwareCategoria, List<HardwareEntity>> equiposPorCategoria = hardware.stream()
                .filter(equipo -> equipo.getEstado() == HardwareEstado.ACTIVO)
                .filter(equipo -> !equipo.getFechaCompra().isBefore(fechaLimite))
                .collect(Collectors.groupingBy(
                        HardwareEntity::getCategoria,
                        () -> new EnumMap<>(HardwareCategoria.class),
                        Collectors.toList()
                ));

        List<CategoriaInventarioResponse> categorias = equiposPorCategoria.entrySet().stream()
                .map(entry -> crearResumenCategoriaFuncional(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(categoria -> categoria.categoria().name()))
                .toList();

        return new InventarioResponse(
                "Funcional/Declarativo",
                generarResumenAi(categorias),
                categorias
        );
    }

    private CategoriaInventarioResponse crearResumenCategoriaFuncional(
            HardwareCategoria categoria,
            List<HardwareEntity> equipos
    ) {
        BigDecimal valorTotal = equipos.stream()
                .map(HardwareEntity::getPrecio)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        DoubleSummaryStatistics resumenPrecios = equipos.stream()
                .collect(Collectors.summarizingDouble(equipo -> equipo.getPrecio().doubleValue()));

        BigDecimal precioPromedio = BigDecimal.valueOf(resumenPrecios.getAverage())
                .setScale(2, RoundingMode.HALF_UP);

        Optional<HardwareEntity> equipoMasCaro = equipos.stream()
                .max(Comparator.comparing(HardwareEntity::getPrecio));

        return new CategoriaInventarioResponse(
                categoria,
                resumenPrecios.getCount(),
                valorTotal,
                precioPromedio,
                equipoMasCaro.map(this::toItemResponse).orElse(null)
        );
    }

    private String generarResumenAi(List<CategoriaInventarioResponse> categorias) {
        long totalEquipos = categorias.stream()
                .mapToLong(CategoriaInventarioResponse::cantidad)
                .sum();
        String nombresCategorias = categorias.stream()
                .map(categoria -> categoria.categoria().name())
                .collect(Collectors.joining(", "));

        try {
            return aiService.generateInventorySummary(totalEquipos, nombresCategorias);
        } catch (RuntimeException exception) {
            return "Inventario procesado: " + totalEquipos + " equipos activos recientes en "
                    + categorias.size() + " categorias.";
        }
    }

    private HardwareItemResponse toItemResponse(HardwareEntity hardware) {
        return new HardwareItemResponse(
                hardware.getId(),
                hardware.getModelo(),
                hardware.getCategoria(),
                hardware.getPrecio(),
                hardware.getFechaCompra(),
                hardware.getEstado()
        );
    }
}
