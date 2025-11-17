 package team22.project.Repository;

 import org.springframework.data.jpa.repository.JpaRepository;
 import org.springframework.stereotype.Repository;
 import team22.project.Model.Entityy;
 import java.util.Optional;

 /**
  * Repository interface for Entityy entity.
  * Extends JpaRepository for standard CRUD operations.
  */
 @Repository
 public interface EntityyRepository extends JpaRepository<Entityy, Integer> {

     /**
      * Finds an Entityy by name.
      * @param name The name to search for.
      * @return Optional Entityy.
      */
     Optional<Entityy> findByName(String name);
 }