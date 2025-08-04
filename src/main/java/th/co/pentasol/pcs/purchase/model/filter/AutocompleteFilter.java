package th.co.pentasol.pcs.purchase.model.filter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutocompleteFilter {
    private String search;
    private String sortBy;
    private String sortOrder;
    private Integer skip;
    private Integer limit;
}
