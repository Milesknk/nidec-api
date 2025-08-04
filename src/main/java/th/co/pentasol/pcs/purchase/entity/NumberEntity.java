package th.co.pentasol.pcs.purchase.entity;

import lombok.Data;

import java.util.Date;

@Data
public class NumberEntity {
    private String reportCd;
    private Integer serialNo;
    private String reportNo;
    private String headerString;
    private String footerString;
    private String formatYyyymmdd;
    private Integer yymmddDigits;
    private Integer startNo;
    private Integer endNo;
    private Integer digits;
    private String reportNm;
    private Integer deletedFlg;
    private String  userId;
    private String  programId;
    private Date createdDatetime;
    private Date  modifiedDatetime;

}
