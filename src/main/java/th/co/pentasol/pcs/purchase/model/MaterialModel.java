package th.co.pentasol.pcs.purchase.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class MaterialModel implements Serializable {
   private static final long serialVersionUID = 1L;
   private String mat_loc_id;
   private String material_no;
   private String storage_location;
   private String created_at;
   private String lastet_inv;
   private String status_material;
   private String valid;
   private String color_style;
}
