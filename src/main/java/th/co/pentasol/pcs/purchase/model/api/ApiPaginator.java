package th.co.pentasol.pcs.purchase.model.api;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
public class ApiPaginator {
    private Integer currentPage;
    private Integer totalPage;
    private Integer totalRecord;
    private Integer pageSize;
}
