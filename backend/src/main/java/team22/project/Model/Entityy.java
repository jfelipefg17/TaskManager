 package team22.project.Model;

 import jakarta.persistence.*;

 /**
  * JPA Entity that represents the "entityys" table in the database.
  * Named Entityy to avoid conflict with the reserved word "Entity".
  * Stores basic information such as name, description, and image file.
  * Each entity has a unique ID as its primary key.
  */
 @Entity
 @Table(name = "entityys")
 public class Entityy {

     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private int id;

     private String name;
     private String description;
     private String imageFile;

     /**
      * Default constructor.
      */
     public Entityy() {
     }

     /**
      * Parameterized constructor.
      * @param id The id.
      * @param name The name.
      * @param description The description.
      * @param imageFile The image file path.
      */
     public Entityy(int id, String name, String description, String imageFile) {
         this.id = id;
         this.name = name;
         this.description = description;
         this.imageFile = imageFile;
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

     /**
      * Getter for description.
      * @return The description.
      */
     public String getDescription() {
         return description;
     }

     /**
      * Setter for description.
      * @param description The description to set.
      */
     public void setDescription(String description) {
         this.description = description;
     }

     /**
      * Getter for imageFile.
      * @return The image file path.
      */
     public String getImageFile() {
         return imageFile;
     }

     /**
      * Setter for imageFile.
      * @param imageFile The image file path to set.
      */
     public void setImageFile(String imageFile) {
         this.imageFile = imageFile;
     }
 }