package th.co.pentasol.pcs.model.filter;

import lombok.Data;
import lombok.EqualsAndHashCode;
import th.co.pentasol.pcs.model.api.Pagination;

@Data
@EqualsAndHashCode(callSuper = true)
public class Filter extends Pagination {
    private String search;
    private String from_date;
    private String to_date;
}
