package th.co.pentasol.pcs.purchase.model.api;

import lombok.Data;

import java.util.List;

@Data
public class Pagination {
    private Integer pageNo;
    private Integer pageSize;
    private String sortBy;
    private String sortOrder;
    private boolean ascOrder;
}
