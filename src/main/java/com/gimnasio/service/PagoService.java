
package com.gimnasio.service;

import com.gimnasio.model.Pago;
import com.gimnasio.model.Usuario;
import com.gimnasio.repository.PagoRepository;
import com.gimnasio.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PagoService {

    private final PagoRepository pagoRepo;
    private final UsuarioRepository usuarioRepo;

    // Constructor para conectar los repositorios
    public PagoService(PagoRepository pagoRepo, UsuarioRepository usuarioRepo) {
        this.pagoRepo = pagoRepo;
        this.usuarioRepo = usuarioRepo;
    }

    // REGISTRAR UN PAGO
    @Transactional
    public Pago registrarPago(Long usuarioId, LocalDate fechaPago,
            BigDecimal monto, LocalDate fechaVencimiento) {

        // Buscar el cliente en la base de datos
        Usuario usuario = usuarioRepo.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException("El cliente no existe"));

        // Verificar que sea un cliente
        if (!"CLIENTE".equals(usuario.getRol())) {
            throw new IllegalArgumentException(
                    "Solo se pueden registrar pagos a clientes");
        }

        // Verificar que el cliente esté activo
        if (!usuario.isActivo()) {
            throw new IllegalArgumentException(
                    "No se puede registrar el pago porque el cliente está inactivo");
        }

        // Validar la fecha de pago
        if (fechaPago == null) {
            throw new IllegalArgumentException(
                    "La fecha de pago es obligatoria");
        }

        // Validar el monto
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser mayor a cero");
        }

        // Validar la fecha de vencimiento
        if (fechaVencimiento == null
                || !fechaVencimiento.isAfter(fechaPago)) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento debe ser posterior a la fecha de pago");
        }

        // Crear y guardar el pago
        Pago pago = new Pago();
        pago.setUsuario(usuario);
        pago.setFechaPago(fechaPago);
        pago.setMonto(monto);
        pago.setFechaVencimiento(fechaVencimiento);

        return pagoRepo.save(pago);
    }

    // CONSULTAR HISTORIAL DE PAGOS DE UN CLIENTE
    public List<Pago> listarHistorial(Long usuarioId) {
        return pagoRepo.findByUsuarioIdOrderByFechaPagoDesc(usuarioId);
    }

    // BUSCAR EL ÚLTIMO PAGO DE UN CLIENTE
    public Optional<Pago> buscarUltimoPago(Long usuarioId) {
        return pagoRepo.findTopByUsuarioIdOrderByFechaPagoDesc(usuarioId);
    }

    // CALCULAR SI UN CLIENTE ESTÁ AL DÍA
    public boolean estaAlDia(Long usuarioId) {

        Optional<Pago> ultimoPago = buscarUltimoPago(usuarioId);

        // Si no tiene pagos registrados, está moroso
        if (ultimoPago.isEmpty()) {
            return false;
        }

        // Comparar la fecha actual con el vencimiento
        LocalDate hoy = LocalDate.now();

        return !hoy.isAfter(
                ultimoPago.get().getFechaVencimiento());
    }

    // CONSULTAR EL ESTADO DE PAGO
    public String obtenerEstadoPago(Long usuarioId) {

        if (estaAlDia(usuarioId)) {
            return "AL DÍA";
        }

        return "MOROSO";
    }

    // LISTAR LOS CLIENTES MOROSOS
    public List<Usuario> listarMorosos() {

        return usuarioRepo.findAll().stream()
                .filter(usuario -> "CLIENTE".equals(usuario.getRol()))
                .filter(usuario -> !estaAlDia(usuario.getId()))
                .collect(Collectors.toList());
    }
}
