package th.co.pentasol.pcs.purchase.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import th.co.pentasol.pcs.purchase.model.DefaultModel;
import java.math.BigDecimal;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper=false)
public class PurchasePlanEntity extends DefaultModel {
	private static final long serialVersionUID = 1L;
	private String p_order_no;
    private Integer p_order_br_no;                                   
    private String prod_no;                                          
    private Integer prod_sub_no;                                     
    private Integer prod_sub_br_no;                                  
    private String division_cd;                                      
    private String factory_cd_from;      
    private Integer proc_div;                                        
    private String factory_cd_to;                                    
    private String supplier_cd; 
    private String supplier_nm;
    private String payment_supplier_cd;                              
    private Integer item_proc_line_no;                               
    private String item_cust_cd;                                     
    private String item_cd;                                          
    private String item_rev_no;
    private String item_nm1;
    private String pur_item_cd;
    private Integer plan_yyyymm;                                     
    private Integer order_date;                                      
    private Integer plan_start_date;                                 
    private Integer plan_delivery_date; //do date                       
    private String delivery_place;                                   
    private BigDecimal plan_qtty;                                    
    private BigDecimal request_qtty;                                 
    private BigDecimal p_order_unit_price;                           
    private Integer vat_div;                                         
    private BigDecimal p_order_price;                                
    private BigDecimal p_order_price_exclude_vat;                    
    private BigDecimal vat_amt;                                      
    private Integer no_unit_price_flg;                               
    private BigDecimal result_amt_qtty;                              
    private BigDecimal request_remain;                               
    private Integer fixed_div;                                       
    private Integer spot_flg;                                        
    private Integer pr_print_flg;                                    
    private String pr_no;    //inst. no.                                         
    private Integer pr_line_no;    //lot no.                                   
    private Integer po_print_flg;                                    
    private String po_no;  //do no                                          
    private Integer po_line_no;                                      
    private Integer start_date;                                      
    private Integer delivery_date;                                   
    private BigDecimal necessary_qtty;                               
    private Integer level;                                           
    private Integer last_proc_flg;                                   
    private Integer item_last_proc_flg;                              
    private Integer expand_div;                                      
    private String planed_item_cust_cd;                              
    private String planed_item_cd;                                   
    private String planed_item_rev_no;                               
    private String parent_item_cust_cd;                              
    private String parent_item_cd;                                   
    private String parent_item_rev_no;                               
    private Integer parent_delivery_date;                            
    private BigDecimal parent_prod_plan_qtty;                        
    private Integer parent_item_proc_line_no;                        
    private String proc_cd;                                          
    private BigDecimal snp;
    private BigDecimal req_qtty;                                     
    private String s_order_no;                                       
    private Integer s_order_br_no;                                   
    private Integer shift_div;                                       
    private BigDecimal plan_qtty_p_order_unit;                       
    private BigDecimal request_qtty_p_order_unit;                    
    private BigDecimal result_amt_qtty_p_order_unit;                 
    private BigDecimal request_remain_p_order_unit;                  
    private Integer finished_flg;                                    
    private String user_id;                                          
    private String program_id;                                       
    private Date created_datetime;                                   
    private Date modified_datetime;                                  
    private String crcy_cd;                                          
    private Integer tag_print_flg;                                   
    private Integer exp_date;                                        
    private String file_name;                                        
    private String file_nm;                                          
    private String file_path;      
    private String p_order_unit_nm;
    private String modified_by;
    private String tag_no;
    private String box_no;
    private String reel_no;
    private String div_no;
    private String time_min;
    private Integer pur_type;
    private String unit_nm;
    private boolean valid;
    private String impNo;
    private String message;
}
