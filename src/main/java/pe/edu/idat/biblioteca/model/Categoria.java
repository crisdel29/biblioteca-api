package pe.edu.idat.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

/** Tabla categoria. Clasifica los libros (Programación, Base de datos, Matemática...). 1:N con Libro. */
@Entity
@Table(name = "categoria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categoria
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50, unique = true)
    private String nombre;
}
