 package team22.project.DTO;

 /**
  * Data Transfer Object for Entityy.
  * Used to transfer Entityy data between layers without exposing the full entity.
  * Currently includes only id and name; expand if needed for description/imageFile.
  */
 public class EntityyDto {
     private int id;
     private String name;

     /**
      * Default constructor.
      */
     public EntityyDto() {
     }

     /**
      * Getter for id.
      * @return The id.
      */
     public int getId() {
         return id;
     }

     /**
      * Setter for id.
      * @param id The id to set.
      */
     public void setId(int id) {
         this.id = id;
     }

     /**
      * Getter for name.
      * @return The name.
      */
     public String getName() {
         return name;
     }

     /**
      * Setter for name.
      * @param name The name to set.
      */
     public void setName(String name) {
         this.name = name;
     }
 }