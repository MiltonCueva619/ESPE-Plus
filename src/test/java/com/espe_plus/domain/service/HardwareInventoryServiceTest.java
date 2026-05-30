package com.espe_plus.domain.service;

import com.espe_plus.domain.dto.CategoriaInventarioResponse;
import com.espe_plus.domain.dto.InventarioResponse;
import com.espe_plus.persistence.HardwareEntity;
import com.espe_plus.persistence.enums.HardwareCategoria;
import com.espe_plus.persistence.enums.HardwareEstado;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HardwareInventoryServiceTest {

    private final HardwareInventoryService service = new HardwareInventoryService(
            null,
            new FakeAIService()
    );

    @Test
    void reportesImperativoYFuncionalCalculanElMismoResultado() {
        List<HardwareEntity> equipos = List.of(
                equipo("Laptop A", HardwareCategoria.LAPTOP, "1000.00", 1, HardwareEstado.ACTIVO),
                equipo("Laptop B", HardwareCategoria.LAPTOP, "2000.00", 2, HardwareEstado.ACTIVO),
                equipo("PC A", HardwareCategoria.PC, "900.00", 3, HardwareEstado.ACTIVO),
                equipo("Servidor viejo", HardwareCategoria.SERVIDOR, "5000.00", 6, HardwareEstado.ACTIVO),
                equipo("PC baja", HardwareCategoria.PC, "1200.00", 1, HardwareEstado.DEBAJA)
        );

        InventarioResponse imperativo = service.generarReporteImperativo(equipos);
        InventarioResponse funcional = service.generarReporteFuncional(equipos);

        assertThat(imperativo.categorias()).hasSize(2);
        assertThat(funcional.categorias()).hasSize(2);
        assertThat(funcional.categorias())
                .usingRecursiveComparison()
                .isEqualTo(imperativo.categorias());

        CategoriaInventarioResponse laptop = imperativo.categorias().stream()
                .filter(categoria -> categoria.categoria() == HardwareCategoria.LAPTOP)
                .findFirst()
                .orElseThrow();

        assertThat(laptop.cantidad()).isEqualTo(2);
        assertThat(laptop.valorTotal()).isEqualByComparingTo("3000.00");
        assertThat(laptop.precioPromedio()).isEqualByComparingTo("1500.00");
        assertThat(laptop.equipoMasCaro().modelo()).isEqualTo("Laptop B");
    }

    private HardwareEntity equipo(
            String modelo,
            HardwareCategoria categoria,
            String precio,
            int antiguedadAnios,
            HardwareEstado estado
    ) {
        return new HardwareEntity(
                modelo,
                categoria,
                new BigDecimal(precio),
                LocalDate.now().minusYears(antiguedadAnios),
                estado
        );
    }

    private static class FakeAIService implements ESPEPlusAIService {
        @Override
        public String generateGreeting(String platform) {
            return "Hola " + platform;
        }

        @Override
        public String generateInventorySummary(long totalEquipos, String categorias) {
            return "Resumen de prueba";
        }
    }
}
