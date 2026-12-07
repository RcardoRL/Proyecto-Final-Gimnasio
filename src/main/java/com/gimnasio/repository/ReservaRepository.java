package com.gimnasio.repository;

import com.gimnasio.model.Reserva;
import com.gimnasio.model.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Cuenta las reservas de una clase según su estado.
    long countByClase_IdAndEstado(Long claseId, EstadoReserva estado);

    // Busca las reservas de una clase según su estado.
    List<Reserva> findByClase_IdAndEstado(
            Long claseId, EstadoReserva estado);

    // Verifica si un cliente ya tiene una reserva para esa clase según su estado.
    boolean existsByClase_IdAndCliente_IdAndEstado(
            Long claseId, Long clienteId, EstadoReserva estado);

    // Busca todas las reservas realizadas por un cliente.
    List<Reserva> findByCliente_Id(Long clienteId);

    // Busca las reservas de un cliente según su estado.
    List<Reserva> findByCliente_IdAndEstado(
            Long clienteId, EstadoReserva estado);

    // Busca todas las reservas de una clase.
    List<Reserva> findByClase_Id(Long claseId);

    // Busca todas las reservas según su estado.
    List<Reserva> findByEstado(EstadoReserva estado);
}