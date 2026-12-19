package es.uclm.rental_platform.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import es.uclm.rental_platform.domain.Property;

@Repository 
public interface PropertyRepository extends JpaRepository<Property,Long>
{
    @Query("""
        select distinct p from Property p
        where (:city is null or lower(p.city) like lower(concat('%', :city, '%')))
          and (:maxPrice is null or p.nightPrice <= :maxPrice)
          and (:minRooms is null or p.rooms >= :minRooms)
          and (:minSurface is null or p.surface >= :minSurface)
          and (:pool is null or p.pool = :pool)
          and (:wifi is null or p.wifi = :wifi)
          and (:garage is null or p.garage = :garage)
          and (:terrace is null or p.terrace = :terrace)
          and (:airCon is null or p.airCon = :airCon)
          and (:petsAllowed is null or p.petsAllowed = :petsAllowed)
          and (:canSmoke is null or p.canSmoke = :canSmoke)
          and (:onlyGirls is null or p.onlyGirls = :onlyGirls)
          and (:onlyBoys is null or p.onlyBoys = :onlyBoys)
          and (:checkIn is null or :checkOut is null or exists (
              select a.id from Availability a where a.property = p
                and a.startDate <= :checkIn and a.finishDate >= :checkOut))
          and (:checkIn is null or :checkOut is null or not exists (
              select b.id from Booking b where b.property = p and b.active = true
                and b.startDate < :checkOut and b.endDate > :checkIn))
        """)
    List<Property> search(
        @Param("city") String city, @Param("maxPrice") Double maxPrice,
        @Param("minRooms") Integer minRooms, @Param("minSurface") Integer minSurface,
        @Param("pool") Boolean pool, @Param("wifi") Boolean wifi,
        @Param("garage") Boolean garage, @Param("terrace") Boolean terrace,
        @Param("airCon") Boolean airCon, @Param("petsAllowed") Boolean petsAllowed,
        @Param("canSmoke") Boolean canSmoke, @Param("onlyGirls") Boolean onlyGirls,
        @Param("onlyBoys") Boolean onlyBoys,
        @Param("checkIn") LocalDate checkIn, @Param("checkOut") LocalDate checkOut);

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
