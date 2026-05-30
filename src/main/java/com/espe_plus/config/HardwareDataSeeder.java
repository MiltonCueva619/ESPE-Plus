package com.espe_plus.config;

import com.espe_plus.persistence.HardwareEntity;
import com.espe_plus.persistence.enums.HardwareCategoria;
import com.espe_plus.persistence.enums.HardwareEstado;
import com.espe_plus.persistence.repository.HardwareRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class HardwareDataSeeder implements CommandLineRunner {
    private static final int TOTAL_REGISTROS = 10_000;

    private final HardwareRepository hardwareRepository;

    public HardwareDataSeeder(HardwareRepository hardwareRepository) {
        this.hardwareRepository = hardwareRepository;
    }

    @Override
    public void run(String... args) {
        if (hardwareRepository.count() > 0) {
            return;
        }

        Random random = new Random(2026);
        List<HardwareEntity> equipos = new ArrayList<>(TOTAL_REGISTROS);
        HardwareCategoria[] categorias = HardwareCategoria.values();

        for (int i = 1; i <= TOTAL_REGISTROS; i++) {
            HardwareCategoria categoria = categorias[random.nextInt(categorias.length)];
            HardwareEstado estado = random.nextDouble() < 0.82
                    ? HardwareEstado.ACTIVO
                    : HardwareEstado.DEBAJA;
            BigDecimal precio = generarPrecio(categoria, random);
            LocalDate fechaCompra = LocalDate.now().minusDays(random.nextInt(365 * 8));

            equipos.add(new HardwareEntity(
                    categoria.name() + "-ESPE-" + String.format("%05d", i),
                    categoria,
                    precio,
                    fechaCompra,
                    estado
            ));
        }

        hardwareRepository.saveAll(equipos);
    }

    private BigDecimal generarPrecio(HardwareCategoria categoria, Random random) {
        int base = switch (categoria) {
            case LAPTOP -> 700;
            case PC -> 500;
            case SERVIDOR -> 2_500;
        };

        return BigDecimal.valueOf(base + random.nextInt(base * 3))
                .setScale(2);
    }
}
