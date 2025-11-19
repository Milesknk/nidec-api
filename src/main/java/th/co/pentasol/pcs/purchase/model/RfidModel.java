package th.co.pentasol.pcs.purchase.model;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class RfidModel extends ReceivingModel implements Serializable {
	private static final long serialVersionUID = 1L;
	private String rfid_no;
	private String rfid_data;
	private String rfid_box;
	private String receiving_no;
	private String rcv_link_no;
	private String kitting_no;
	private Integer item_no;
	private Integer received_flg;
	private Integer issued_flg;
	private Integer box_flg;
	private Integer deleted_flg;
	private String programId;
	private String userId;
}
