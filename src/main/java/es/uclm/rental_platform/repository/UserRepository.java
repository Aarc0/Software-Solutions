package es.uclm.rental_platform.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import es.uclm.rental_platform.domain.User;

@Repository  
public interface UserRepository extends JpaRepository<User,Long>
{

    //Reescribo los métodos para que podamos saber de manera
    //más visual qué operaciones hay
    boolean existsByEmail(String email);

    @Override 
    <S extends User> S save(S entity); //INSERT / UPDATE entidad

    Optional<User> findByEmail(String email); //Necesario para verificar el inicio de sesion

    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.wishlistProperties p LEFT JOIN FETCH p.photos WHERE u.id = :id")
    Optional<User> findByIdWithWishlist(@Param("id") Long id);

    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.wishlistProperties p LEFT JOIN FETCH p.photos WHERE u.email = :email")
    Optional<User> findByEmailWithWishlist(@Param("email") String email);

    @Override
    Optional<User> findById(Long id);

    @Override
    List<User> findAll();

    @Override
    void delete(User entity);         //Elimina entidad específica se le pasa su objeto

    @Override
    void deleteById(Long id);             //Elimina entidad pasandole su ID

    @Override
    boolean existsById(Long id);          //Comprueba si existe una entidad con ese ID


}
