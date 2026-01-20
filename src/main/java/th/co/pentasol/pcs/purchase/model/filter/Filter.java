package th.co.pentasol.pcs.purchase.model.filter;

import java.util.Date;

import lombok.Data;
import lombok.EqualsAndHashCode;
import th.co.pentasol.pcs.purchase.model.api.Pagination;

@Data
@EqualsAndHashCode(callSuper = true)
public class Filter extends Pagination {
    private String search;
    private String modifiedBy;
    private Date modifiedDate;
   	private String from_date;
   	private String to_date;
   	private String from_time;
   	private String to_time;
}
