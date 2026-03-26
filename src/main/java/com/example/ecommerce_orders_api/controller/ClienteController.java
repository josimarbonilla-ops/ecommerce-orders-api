package com.example.ecommerce_orders_api.controller;

import com.example.ecommerce_orders_api.domain.Cliente;
import com.example.ecommerce_orders_api.repository.ClienteRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la gestión integral de Clientes.
 * Expone endpoints para el registro, consulta, actualización y eliminación de usuarios.
 * Conectado directamente con la base de datos en Supabase.
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Endpoints para la gestión de usuarios y compradores")
public class ClienteController {

    private final ClienteRepository clienteRepository;

    /**
     * Obtiene una lista paginada de todos los clientes.
     * Útil para interfaces administrativas que manejan grandes volúmenes de usuarios.
     * @param pageable Configuración de paginación (por defecto 10 registros, ordenados por nombre).
     * @return Página de clientes registrados.
     */
    @Operation(
            summary = "Listar clientes paginados",
            description = "Obtiene una lista de todos los clientes. Soporta paginación y ordenamiento."
    )
    @GetMapping
    public ResponseEntity<Page<Cliente>> listar(
            @Parameter(description = "Parámetros de paginación", example = "page=0&size=10&sort=nombre,desc")
            @PageableDefault(size = 10, sort = "nombre") Pageable pageable) {
        return ResponseEntity.ok(clienteRepository.findAll(pageable));
    }

    /**
     * Busca un cliente específico por su identificador único.
     * @param id ID del cliente.
     * @return El objeto Cliente encontrado.
     * @throws RuntimeException Si el cliente no existe.
     */
    @Operation(summary = "Obtener cliente por ID", description = "Retorna un solo cliente basado en su identificador único.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un cliente con ese ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> obtenerPorId(@PathVariable Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
        return ResponseEntity.ok(cliente);
    }

    /**
     * Registra un nuevo cliente en la base de datos.
     * @param cliente Objeto Cliente enviado en el cuerpo de la petición.
     * @return El cliente creado con su ID generado.
     */
    @Operation(summary = "Crear nuevo cliente", description = "Registra un cliente. Valida formato de email y campos obligatorios.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "Conflicto: El email ya está en uso")
    })
    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody Cliente cliente) {
        Cliente nuevoCliente = clienteRepository.save(cliente);
        return new ResponseEntity<>(nuevoCliente, HttpStatus.CREATED);
    }

    /**
     * Actualiza la información de un cliente existente (Nombre y Email).
     * Es como corregir la ficha de un amigo en nuestra lista.
     * @param id ID del cliente a editar.
     * @param detallesActualizados Objeto con los nuevos datos.
     * @return El cliente con los datos actualizados.
     */
    @Operation(summary = "Actualizar cliente", description = "Modifica el nombre o email de un cliente existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente actualizado con éxito"),
            @ApiResponse(responseCode = "404", description = "No se encontró el cliente para actualizar")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Cliente> actualizar(
            @Parameter(description = "ID del cliente a editar") @PathVariable Long id,
            @Valid @RequestBody Cliente detallesActualizados) {

        // 1. Buscamos al cliente actual
        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede actualizar: Cliente no encontrado con ID: " + id));

        // 2. Aplicamos los cambios (borramos lo viejo, escribimos lo nuevo)
        clienteExistente.setNombre(detallesActualizados.getNombre());
        clienteExistente.setEmail(detallesActualizados.getEmail());

        // 3. Guardamos la ficha corregida
        Cliente clienteGuardado = clienteRepository.save(clienteExistente);

        return ResponseEntity.ok(clienteGuardado);
    }

    /**
     * Elimina un cliente del sistema.
     * @param id ID del cliente a eliminar.
     * @return 204 No Content si la operación es exitosa.
     */
    @Operation(summary = "Eliminar cliente", description = "Elimina físicamente el registro del cliente de la base de datos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "No se encontró el cliente para eliminar")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar: Cliente no encontrado con ID: " + id);
        }
        clienteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}