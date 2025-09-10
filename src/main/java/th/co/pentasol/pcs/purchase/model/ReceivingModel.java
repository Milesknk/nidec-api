package th.co.pentasol.pcs.purchase.model;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import th.co.pentasol.pcs.purchase.entity.PurchasePlanEntity;

@Data
@EqualsAndHashCode(callSuper=false)
public class ReceivingModel extends PurchasePlanEntity implements Serializable {
	private static final long serialVersionUID = 1L;
	private Integer rowNo;
	private String rcv_no;
	private BigDecimal rcv_cavbox;
	private String rcv_cavno;
	private String rcv_flag;
	private String rcv_flag_out;
	private String rcv_flag_print;
	private String rcv_label_flagscan;
	private String new_rcv_link_no;
	private String rcv_link_no;
	private Integer rcv_link_rev_no;
	private String rcv_part_code;
	private BigDecimal rcv_qty_of_box;
	private BigDecimal rcv_qtybalance;
	private BigDecimal rcv_qtyprint;
	private BigDecimal rcv_qtyrej;
	private BigDecimal rcv_qtyuai;
	private String rcv_remark;
	private String rcv_run_id;
	private String rcv_runing;
	private String rcv_date;
	private String rcv_time;
	private String rcv_emp_code;
	private String rcv_locate_code;
	private String rcv_inv;
	private String rcv_user;
	private String rcv_unit;
	private String rcv_pono;
	private String cust_pn;
	private String dwg_no; 
	private BigDecimal rcv_lot_size;
	private String part_code;
	private String locate_name;
	private String model_code;
	private String model_name;
	private String group_code;
	private String place_code;
	private String rcv_vd_code;
	private String vd_name;
	private String p_order_no;
	private String rfid_no;
	private Integer received_flg;
	private String status;
	private String valid;
	private String color_style;
	private String programId;
	private String userId;
	private BigDecimal rcv_plan_qtty;
	private BigDecimal rcv_result_qtty;
	private BigDecimal rcv_remain_qtty;
	private String lotNo;
}
