package th.co.pentasol.pcs.purchase.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@SuppressWarnings("all")
@Data
public class PurchaseDataEntity {
    private String  pOrderNo;
    private Integer procDiv;
    private String  supplierCd;
    private String  supplierName;
    private Integer itemProcLineNo;
    private String  materialType;
    private String  itemCustCd;
    private String  itemCd;
    private String  itemRevNo;
    private String  itemNm1;
    private Integer planYyyymm;
    private Integer orderDate;
    private Integer planStartDate;
    private Integer planDeliveryDate;
    private String  deliveryPlace;
    private BigDecimal pOrderUnitPrice;
    private BigDecimal pOrderPrice;
    private String prNo;
    private Integer poPrintFlg;
    private String poNo;
    private Integer poLineNo;
    private String  procCd;
    private Integer thin;
    private Integer width;
    private Integer length;
    private BigDecimal snp;
    private BigDecimal weight;
    private BigDecimal requestQttyPOrderUnit;
    private BigDecimal resultAmtQttyPOrderUnit;
    private BigDecimal requestRemainPOrderUnit;
    private String  crcyCd;
    private String  sOrderNo;
    private String  stockPlaceCd;
    private String  shipmentPlaceCd;
    private Integer tagPrintFlg;
    private Integer finishedFlg;
    private String  userId;
    private String  programId;
    private Date createdDatetime;
    private Date  modifiedDatetime;
    private boolean duplicate;
    private String prodNo;
    private Integer qrScanFlg;
}
