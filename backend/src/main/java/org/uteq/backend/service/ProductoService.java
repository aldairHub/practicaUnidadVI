package org.uteq.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.uteq.backend.dto.ProductoRequest;
import org.uteq.backend.dto.ProductoResponse;
import org.uteq.backend.entity.Producto;
import org.uteq.backend.repository.ProductoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String buscar, String categoria) {
        List<Producto> lista;

        if (StringUtils.hasText(buscar)) {
            lista = productoRepository.buscar(buscar.trim());
        } else if (StringUtils.hasText(categoria)) {
            lista = productoRepository.findByCategoriaIgnoreCaseAndActivoTrue(categoria.trim());
        } else {
            lista = productoRepository.findByActivoTrueOrderByFechaCreacionDesc();
        }

        return lista.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        Producto p = productoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public List<String> listarCategorias() {
        return productoRepository.findCategorias();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        if (productoRepository.existsByNombreIgnoreCaseAndActivoTrue(req.getNombre())) {
            throw new RuntimeException("Ya existe un producto con el nombre: " + req.getNombre());
        }
        Producto guardado = productoRepository.save(toEntity(req));
        return toResponse(guardado);
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto p = productoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

        if (productoRepository.existsByNombreIgnoreCaseAndIdNot(req.getNombre(), id)) {
            throw new RuntimeException("Ya existe otro producto con el nombre: " + req.getNombre());
        }

        p.setNombre(req.getNombre());
        p.setDescripcion(req.getDescripcion());
        p.setPrecio(req.getPrecio());
        p.setStock(req.getStock());
        p.setCategoria(req.getCategoria());
        p.setImagenUrl(req.getImagenUrl());

        return toResponse(productoRepository.save(p));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto p = productoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        p.setActivo(false);
        productoRepository.save(p);
    }

    private ProductoResponse toResponse(Producto p) {
        return ProductoResponse.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .precio(p.getPrecio())
                .stock(p.getStock())
                .categoria(p.getCategoria())
                .imagenUrl(p.getImagenUrl())
                .estadoStock(estadoStock(p.getStock()))
                .fechaCreacion(p.getFechaCreacion())
                .fechaActualizacion(p.getFechaActualizacion())
                .build();
    }

    private Producto toEntity(ProductoRequest req) {
        return Producto.builder()
                .nombre(req.getNombre())
                .descripcion(req.getDescripcion())
                .precio(req.getPrecio())
                .stock(req.getStock())
                .categoria(req.getCategoria())
                .imagenUrl(req.getImagenUrl())
                .build();
    }

    private String estadoStock(int stock) {
        if (stock == 0)  return "Sin stock";
        if (stock <= 10) return "Poco stock";
        return "Disponible";
    }
}
