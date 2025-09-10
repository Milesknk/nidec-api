package th.co.pentasol.pcs.purchase.model;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class KittingModel extends RfidModel implements Serializable {
	private static final long serialVersionUID = 1L;
	private Integer id;
	private String material_slip;
	private String storage_location_sap;
	private String posting_date;
	private String dcument_date;
   	private String user_login;
   	private String kitting_no;
   	private String part_group;
   	private String part_code;
   	private String part_name;
   	private BigDecimal qty;
   	private String shift;
   	private String pd_receive;
   	private String remarks;
   	private String types;
   	private String product;
   	private String model;
   	private String department_requested;
   	private String name_request;
   	private String name_approved;
   	private String created_at;
   	private BigDecimal qty_requested;
   	private String remark;
   	private String rev;
   	private String approved_status;
   	private String approved_datetime;
   	private String valid;
   	private String color_style;
   	private String typeRequest;
   	private String programId;
   	private String userId;
   	private String created_date;
   	private String created_time;
   	private String user_id;
	private String received_user;
	private Integer received_date;
	private String received_time;
	private Integer received_flg;
	private String issued_user;
	private Integer issued_date;
	private String issued_time;
	private Integer issued_flg;
	private String wh_user;
	private Integer wh_date;
	private String wh_date_str;
	private String wh_time;
	private Integer wh_flg;
	private String wh_remark;
	private String pd_user;
	private Integer pd_date;
	private String pd_date_str;
	private String pd_time;
	private Integer pd_flg;
	private String pd_remark;
	private String issued_from_tag;
}
