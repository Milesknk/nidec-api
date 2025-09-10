package th.co.pentasol.pcs.purchase.model.request;

import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import th.co.pentasol.pcs.purchase.model.filter.Filter;

@Data
@EqualsAndHashCode(callSuper=false)
public class PurchaseFilterModel extends Filter {
	private Date dateFrom;
	private Date dateTo;
	private String timeFrom;
	private String timeTo;
	private String dateFromStr;
	private String dateToStr;
	private String from_date;//for nidec api
	private String to_date;//for nidec api
	private String from_time;//for nidec api
	private String to_time;//for nidec api
	private String box_from_date;
   	private String box_to_date;
	private String issued_date_from;
   	private String issued_date_to;
	private String rcv_no;
	private String kitting_no;
	private String rcv_link_no;
	private String part_code;
	private Boolean received_flg;
	private Boolean issued_flg;
	private Boolean wh_flg;
	private Boolean pd_flg;
	private String lot_no;
	private String groupBy;
	private Boolean haveStock;
	private String place_code;
}
