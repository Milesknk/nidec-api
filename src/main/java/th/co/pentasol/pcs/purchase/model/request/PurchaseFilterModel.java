package th.co.pentasol.pcs.purchase.model.request;

import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import th.co.pentasol.pcs.purchase.model.filter.Filter;

@Data
@EqualsAndHashCode(callSuper=false)
public class PurchaseFilterModel extends Filter {
	//import
   	private Date importDateFrom;
   	private Date importDateTo;
   	private Date boxDateFrom;
   	private Date boxDateTo;
   	private Date issuedDateFrom;
   	private Date issuedDateTo;
   	private String box_from_date;
   	private String box_to_date;
   	private String issued_date_from;
   	private String issued_date_to;
   	private Date timeFrom;
   	private Date timeTo;
   	private String material_no;
	
	//rcv
   	private String rcv_no;
	private String rfid_no;
   	private String rcv_cavno;
   	private String rcv_run_id;
	private String rcv_link_no;
	private String rcv_runing;
	private String part_code;
   	private Date rcv_date;
   	private Date rcv_time;
   	private String group_code;
	private String place_code;
   	private String vd_code;
   	private String vd_name;
	
	//kitting
   	private String kitting_no;
   	private String rfid_box;
   	private String material_slip;
   	private String part_group;
   	private String model;
   	private Date created_date;
   	private Date created_time;
	private boolean whSent;
	private boolean pdReceived;
	
	//stock
	private String groupBy;
	private String lot_no;
	private boolean haveStock;
}
