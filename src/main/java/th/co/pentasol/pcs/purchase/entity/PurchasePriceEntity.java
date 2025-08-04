package th.co.pentasol.pcs.purchase.entity;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class PurchasePriceEntity {
	private String supplier_cd;
	private String supplier_nm;
	private String item_cust_cd;                  
	private String item_cd;                       
	private String item_rev_no;                   
	private String pur_item_cust_cd;              
	private String pur_item_cd;                   
	private String pur_item_rev_no;      
	private String item_nm1;	
	private Integer serial_no;                    
	private Integer effect_date;                  
	private Integer exp_date;                     
	private BigDecimal p_order_unit_price;        
	private Integer no_unit_price_flg;            
	private BigDecimal p_order_rate;              
	private BigDecimal min_p_order_qtty;          
	private Integer p_order_lead_time;            
	private String p_order_unit_nm;               
	private String p_order_packing;               
	private BigDecimal snp;                       
	private BigDecimal round_qtty;                
	private BigDecimal yield_rate;
	private String crcy_cd;	
	private String deliverly_place_cd;
}
