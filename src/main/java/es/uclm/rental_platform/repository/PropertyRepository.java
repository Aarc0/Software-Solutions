package es.uclm.rental_platform.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import es.uclm.rental_platform.domain.Property;

@Repository 
public interface PropertyRepository extends JpaRepository<Property,Long>
{
    //Reescribo los métodos para que podamos saber de manera
    //más visual qué operaciones hay
    
    @Override 
    <S extends Property> S save(S entity); //INSERT / UPDATE entidad

    @Override
    Optional<Property> findById(Long id); //Busca entidad por su ID

    @Override
    @EntityGraph(attributePaths = "photos")
    List<Property> findAll();             //Lista con todas las entidades

    @Override
    void delete(Property entity);         //Elimina entidad específica se le pasa su objeto

    @Override
    void deleteById(Long id);             //Elimina entidad pasandole su ID

    @Override
    boolean existsById(Long id);          //Comprueba si existe una entidad con ese ID
    
}
