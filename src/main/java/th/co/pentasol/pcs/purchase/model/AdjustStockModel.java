package th.co.pentasol.pcs.purchase.model;

import java.util.Date;

import lombok.Data;
import lombok.EqualsAndHashCode;
@Data
@EqualsAndHashCode(callSuper=false)
public class AdjustStockModel extends ReceivingModel {
	private static final long serialVersionUID = 1L;
	private String  rfid_no;
	private String  rfid_data;
	private String  adjustType;
	private Date    stInoutDate;
	private String  stInoutTimeAct;
	private String  placeCode;
	private String	itemCustCd;	
	private String	itemCode;				
	private String	itemRevNo;		
	private String  itemName;
	private String  factAbbrnm;
	private String  procCode;
	private String  procName;
	private String  unit;
	private Date    createdDatetime;
	private boolean haveStockQtty;
	private String  msgCantAdjust;
	private Integer outOfRangeThisMonthEnd;
	private Integer outOfRangeNextMonthEnd;
	private Date    sysThisMonthStartDate;
	private Date    sysNextMonthEndDate;
	private Integer thisMonthStartDate;
	private Integer thisMonthEndDate;
	private Integer stockyyyymm;
	private Double  firstGoodStockQtty;
	private Double  firstNgStockQtty;
	private Double  currentGoodStockQtty;
	private Double  currentNgStockQtty;
	private Double  goodStockQtty;
	private Double  ngStockQtty;
	private Double  adjustQtty;
	private Double  adjustNgQtty;
	private Integer inoutDateFrom;
	private Integer inoutDateTo;
	private Double  inoutQtty;
	private Integer modeDiv;
	private String  lotNo;
	private Integer canDeleteFlg;
	private Integer inoutDate;
	private Integer inoutDiv;
	private String  inoutTimeAct;	
	private String  user_id;					
	private String  program_id;	
}
