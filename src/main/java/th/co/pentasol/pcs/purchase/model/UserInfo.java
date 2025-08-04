package th.co.pentasol.pcs.purchase.model;

import lombok.Data;

import java.util.Date;
import java.util.Locale;

@Data
public class UserInfo {
    private Long userId;
    private String userName;
    private Locale locale;
    private String ipAddress;
    private Date modifiedDateTime;
    private String programId;
}
