package pe.edu.idat.biblioteca.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.idat.biblioteca.dto.request.CategoriaRequest;
import pe.edu.idat.biblioteca.dto.response.CategoriaResponse;
import pe.edu.idat.biblioteca.exception.ConflictoException;
import pe.edu.idat.biblioteca.mapper.CategoriaMapper;
import pe.edu.idat.biblioteca.model.Categoria;
import pe.edu.idat.biblioteca.repository.CategoriaRepository;
import pe.edu.idat.biblioteca.service.CategoriaService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaServiceImpl implements CategoriaService
{
    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    @Override
    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe la categoría " + nombre);
        }
        return categoriaMapper.toResponse(categoriaRepository.save(Categoria.builder().nombre(nombre).build()));
    }

    @Override
    public List<CategoriaResponse> listar() {
        return categoriaMapper.toResponseList(categoriaRepository.findAllByOrderByNombreAsc());
    }
}
