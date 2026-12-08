package pe.edu.idat.biblioteca.service;

import pe.edu.idat.biblioteca.dto.request.CategoriaRequest;
import pe.edu.idat.biblioteca.dto.response.CategoriaResponse;

import java.util.List;

public interface CategoriaService
{
    CategoriaResponse crear(CategoriaRequest request);

    List<CategoriaResponse> listar();
}
