package th.co.pentasol.pcs.purchase.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemEntity {
    private String item_cust_cd;
    private String item_cd;
    private String item_rev_no;
    private String item_nm1;
    private String item_nm2;
    private String item_group_1_div;
    private String item_group_nm;
    private Integer proc_div;
    private String  proc_cd;
    private String  work_place_cd;
    private String  stock_unit_nm;
    private String  pur_item_cd;
    private String  p_order_unit_nm;
    private String  stock_place_cd;
    private BigDecimal snp;
}
