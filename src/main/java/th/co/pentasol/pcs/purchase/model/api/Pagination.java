package th.co.pentasol.pcs.purchase.model.api;

import lombok.Data;

@Data
public class Pagination {
    private Integer pageNo;
    private Integer pageSize;
    private String sortBy;
    private String sortOrder;
    private boolean ascOrder;
}
