package th.co.pentasol.pcs.purchase.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dropdown {
    private Object value;
    private String label;
}
