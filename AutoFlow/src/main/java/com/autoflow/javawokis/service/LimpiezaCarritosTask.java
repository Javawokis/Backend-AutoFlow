package com.autoflow.javawokis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Limpieza diaria de carritos de visitante abandonados.
 * Cada visitante que agrega un producto sin iniciar sesión deja un carrito con su session_id;
 * si no vuelve en 30 días, se borra para que la tabla carrito no crezca sin límite.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LimpiezaCarritosTask {

    static final int DIAS_DE_VIDA = 30;

    private final CarritoService carritoService;

    /** Todos los días a las 3:00 a. m., hora de la Ciudad de México. */
    @Scheduled(cron = "0 0 3 * * *", zone = "America/Mexico_City")
    public void borrarCarritosAbandonados() {
        int borrados = carritoService.borrarCarritosDeVisitanteAnterioresA(
                LocalDateTime.now().minusDays(DIAS_DE_VIDA));
        if (borrados > 0) {
            log.info("Se borraron {} carritos de visitante abandonados", borrados);
        }
    }
}
