package com.luxury_sales.ms_ventas.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.luxury_sales.ms_ventas.dto.PagoRequestDTO;
import com.luxury_sales.ms_ventas.dto.PagoResponseDTO;
import com.luxury_sales.ms_ventas.dto.ProductoResponseDTO;
import com.luxury_sales.ms_ventas.dto.UsuarioResponseDTO;
import com.luxury_sales.ms_ventas.dto.VentaRequestDTO;
import com.luxury_sales.ms_ventas.dto.VentaResponseDTO;
import com.luxury_sales.ms_ventas.model.Venta;
import com.luxury_sales.ms_ventas.repository.VentaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final WebClient productoWebClient;
    private final WebClient usuarioWebClient;
    private final WebClient pagosWebClient;

    private VentaResponseDTO mapToDTO(Venta venta) {
        VentaResponseDTO dto = new VentaResponseDTO();
        dto.setId(venta.getId());
        dto.setProductoId(venta.getProductoId());
        dto.setUsuarioId(venta.getUsuarioId());
        dto.setCantidad(venta.getCantidad());
        dto.setTotal(venta.getTotal());
        dto.setMetodoPago(venta.getMetodoPago());
        dto.setEstadoPago(venta.getEstadoPago());
        dto.setFechaVenta(venta.getFechaVenta());
        dto.setMensaje("Operacion exitosa.");
        return dto;
    }

    private UsuarioResponseDTO validarUsuario(Long usuarioId) {
        try {
            UsuarioResponseDTO usuario = usuarioWebClient.get()
                    .uri("/api/usuarios/" + usuarioId)
                    .retrieve()
                    .bodyToMono(UsuarioResponseDTO.class)
                    .block();
            if (usuario == null) {
                throw new RuntimeException("Usuario no encontrado.");
            }
            return usuario;
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Usuario " + usuarioId + " no encontrado.");
        } catch (Exception e) {
            throw new RuntimeException("ms-usuario no disponible.");
        }
    }

    private ProductoResponseDTO validarProducto(Long productoId) {
        try {
            ProductoResponseDTO producto = productoWebClient.get()
                    .uri("/api/productos/" + productoId)
                    .retrieve()
                    .bodyToMono(ProductoResponseDTO.class)
                    .block();
            if (producto == null) {
                throw new RuntimeException("Producto no encontrado.");
            }
            return producto;
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Producto " + productoId + " no encontrado.");
        } catch (Exception e) {
            throw new RuntimeException("ms-producto no disponible.");
        }
    }

    public List<VentaResponseDTO> obtenerTodas() {
        return ventaRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public Optional<VentaResponseDTO> obtenerPorId(Long id) {
        return ventaRepository.findById(id)
                .map(this::mapToDTO);
    }

    public VentaResponseDTO registrarVenta(VentaRequestDTO requestDTO) {
        validarUsuario(requestDTO.getUsuarioId());
        ProductoResponseDTO producto = validarProducto(requestDTO.getProductoId());

        Double precio = Double.parseDouble(producto.getPrecio());
        Double totalCalculado = precio * requestDTO.getCantidad();

        PagoRequestDTO pagoRequest = new PagoRequestDTO();
        pagoRequest.setProductoId(requestDTO.getProductoId());
        pagoRequest.setCantidad(requestDTO.getCantidad());
        pagoRequest.setMetodoPago(requestDTO.getMetodoPago());

        PagoResponseDTO pagoResponse;
        try {
            pagoResponse = pagosWebClient.post()
                    .uri("/pagos")
                    .bodyValue(pagoRequest)
                    .retrieve()
                    .bodyToMono(PagoResponseDTO.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error al procesar el pago.");
        } catch (Exception e) {
            throw new RuntimeException("ms-pagos no disponible.");
        }

        if (pagoResponse == null) {
            throw new RuntimeException("El pago no pudo ser procesado.");
        }

        Venta venta = new Venta();
        venta.setProductoId(requestDTO.getProductoId());
        venta.setUsuarioId(requestDTO.getUsuarioId());
        venta.setCantidad(requestDTO.getCantidad());
        venta.setTotal(totalCalculado);
        venta.setMetodoPago(requestDTO.getMetodoPago());
        venta.setMetodoPago(pagoResponse.getMetodoPago() != null ? pagoResponse.getMetodoPago() : requestDTO.getMetodoPago());
        venta.setEstadoPago("APROBADO");

        return mapToDTO(ventaRepository.save(venta));
    }

    public VentaResponseDTO actualizar(Long id, VentaRequestDTO requestDTO) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta " + id + " no encontrada."));

        validarUsuario(requestDTO.getUsuarioId());
        ProductoResponseDTO producto = validarProducto(requestDTO.getProductoId());

        Double precio = Double.parseDouble(producto.getPrecio());
        Double totalRecalculado = precio * requestDTO.getCantidad();

        venta.setProductoId(requestDTO.getProductoId());
        venta.setUsuarioId(requestDTO.getUsuarioId());
        venta.setCantidad(requestDTO.getCantidad());
        venta.setTotal(totalRecalculado);
        venta.setMetodoPago(requestDTO.getMetodoPago());
        venta.setEstadoPago("ACTUALIZADO");

        return mapToDTO(ventaRepository.save(venta));
    }

    public void eliminar(Long id) {
        if (!ventaRepository.existsById(id)) {
            throw new RuntimeException("Venta " + id + " no encontrada.");
        }
        ventaRepository.deleteById(id);
    }
}