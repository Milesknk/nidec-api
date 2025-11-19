package th.co.pentasol.pcs.purchase.model.filter;

import lombok.Data;
import lombok.EqualsAndHashCode;
import th.co.pentasol.pcs.purchase.model.api.Pagination;

@Data
@EqualsAndHashCode(callSuper = true)
public class Filter extends Pagination {
    private String search;
    private String from_date;
    private String to_date;
}
