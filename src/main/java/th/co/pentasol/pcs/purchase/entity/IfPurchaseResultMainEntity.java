package th.co.pentasol.pcs.purchase.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class IfPurchaseResultMainEntity {
    private String parentBatNo;
    private String batNo;
    private Integer modeDiv;
    private String pResultNo;
    private Integer slipDiv;
    private String pOrderNo;
    private Integer pOrderBrNo;
    private String prodNo;
    private long factory_cd_from;
    private long factory_cd_to;
    private String supplierCd;
    private String itemCustCd;
    private String itemCd;
    private String itemRevNo;
    private String itemNm1;
    private Integer thin;
    private Integer width;
    private Integer length;
    private String materialType;
    private Integer planDeliveryDate;
    private String deliveryPlace;
    private String purchasePerson;
    private String prNo;
    private String poNo;
    private String procCd;
    private String invoiceNo;
    private BigDecimal snp;
    private BigDecimal resultQttyPorderUnit;
    private BigDecimal ngQttyPorderUnit;
    private Integer pResultDate;
    private String pResultLotNo;
    private Integer pResultTimeAct;
    private Integer invoiceDate;
    private Integer finishedFlg;
    private String tagNo;
    private BigDecimal coilQtty;
    private BigDecimal weight;
    private String userId;
    private String programId;
    private Date createdDatetime;
    private Date modifiedDatetime;
}
