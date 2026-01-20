package th.co.pentasol.pcs.purchase.model;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
public class DefaultModel implements Serializable{
	private static final long serialVersionUID = 1L;
	private String modifiedBy;
	private Date modifiedDate;
}

