
package com.gimnasio.repository;

import com.gimnasio.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    // Busca todos los pagos de un cliente y los ordena
    // desde el más reciente hasta el más antiguo
    List<Pago> findByUsuarioIdOrderByFechaPagoDesc(Long usuarioId);

    // Busca el último pago registrado de un cliente
    Optional<Pago> findTopByUsuarioIdOrderByFechaPagoDesc(Long usuarioId);

    // Busca todos los pagos registrados y los ordena por fecha
    List<Pago> findAllByOrderByFechaPagoDesc();
}
