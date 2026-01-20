package th.co.pentasol.pcs.purchase.daoimpl;

import java.util.List;
import javax.sql.DataSource;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;
import org.springframework.stereotype.Component;
import th.co.pentasol.pcs.purchase.entity.PurchasePlanEntity;
import th.co.pentasol.pcs.purchase.model.KittingModel;
import th.co.pentasol.pcs.purchase.model.ReceivingModel;
import th.co.pentasol.pcs.purchase.util.MySqlUtil;

@Component
public class PurchaseImportDaoImpl{
    NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    JdbcTemplate jdbcTemplate;

    public PurchaseImportDaoImpl(DataSource dataSource) {
    	this.jdbcTemplate = new JdbcTemplate(dataSource);
    	this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
    }

    public int[] savePlan(List<PurchasePlanEntity> entityList) {
        StringBuilder sql = new StringBuilder();		
        sql.append("INSERT INTO pur_data SET ");
        sql.append("p_order_no = :p_order_no, ");
        sql.append("p_order_br_no = :p_order_br_no, ");
        sql.append("prod_no = :prod_no, ");
        sql.append("prod_sub_no = :prod_sub_no, ");
        sql.append("prod_sub_br_no = :prod_sub_br_no, ");
        sql.append("division_cd  = :division_cd , ");
        sql.append("factory_cd_from  = :factory_cd_from , ");
        sql.append("proc_div  = :proc_div , ");
        sql.append("factory_cd_to  = :factory_cd_to , ");
        sql.append("supplier_cd  = :supplier_cd , ");
        sql.append("payment_supplier_cd  = :payment_supplier_cd , ");
        sql.append("item_proc_line_no  = :item_proc_line_no , ");
        sql.append("item_cust_cd  = :item_cust_cd , ");
        sql.append("item_cd  = :item_cd , ");
        sql.append("item_rev_no = :item_rev_no, ");
        sql.append("plan_yyyymm = :plan_yyyymm, ");
        sql.append("order_date = :order_date, ");
        sql.append("plan_start_date = :plan_start_date, ");
        sql.append("plan_delivery_date = :plan_delivery_date, ");
        sql.append("delivery_place = :delivery_place, ");
        sql.append("plan_qtty = :plan_qtty, ");
        sql.append("request_qtty = :request_qtty, ");
        sql.append("p_order_unit_price = :p_order_unit_price, ");
        sql.append("vat_div = :vat_div, ");
        sql.append("p_order_price = :p_order_price, ");
        sql.append("p_order_price_exclude_vat = :p_order_price_exclude_vat, ");
        sql.append("vat_amt = :vat_amt, ");
        sql.append("no_unit_price_flg = :no_unit_price_flg, ");
        sql.append("result_amt_qtty = 0, ");
        sql.append("request_remain = :request_remain, ");
        sql.append("fixed_div = :fixed_div, ");
        sql.append("spot_flg = 0, ");
        sql.append("pr_print_flg = 0, ");
        sql.append("pr_no = :pr_no, ");
        sql.append("pr_line_no = :pr_line_no, ");                
        sql.append("po_print_flg = 0, ");
        sql.append("po_no = :po_no, ");
        sql.append("po_line_no  = :po_line_no , ");
        sql.append("start_date  = :start_date , ");
		sql.append("delivery_date  = :delivery_date , ");
		sql.append("proc_cd  = :proc_cd , ");
		sql.append("snp  = :snp , ");
		sql.append("s_order_no  = :s_order_no , ");
		sql.append("s_order_br_no  = :s_order_br_no , ");
		sql.append("shift_div  = :shift_div , ");
		sql.append("plan_qtty_p_order_unit  = :plan_qtty_p_order_unit , ");
		sql.append("request_qtty_p_order_unit  = :request_qtty_p_order_unit , ");
		sql.append("result_amt_qtty_p_order_unit  = 0, ");
		sql.append("request_remain_p_order_unit = :request_remain_p_order_unit, ");	
		sql.append("unit_nm = :p_order_unit_nm, ");
		sql.append("finished_flg = :finished_flg, ");
		sql.append("user_id = :user_id, ");
		sql.append("program_id = :program_id, ");
		sql.append("created_datetime = NOW(); ");
        SqlParameterSource[] params = SqlParameterSourceUtils.createBatch(entityList.toArray());
        return namedParameterJdbcTemplate.batchUpdate(sql.toString(), params);
    }
    
    public int[] saveRcv(List<ReceivingModel> entityList) {
        StringBuilder sql = new StringBuilder();		
        sql.append("INSERT INTO receiving_data SET ");
        sql.append("rcv_no = :rcv_no, ");
        sql.append("rcv_run_id = :rcv_run_id, ");
        sql.append("part_code = :part_code, ");
        sql.append("rfid_no = :rfid_no, ");
        sql.append("p_order_no = :p_order_no, ");
        sql.append("rcv_cavbox = :rcv_cavbox, ");
        sql.append("rcv_cavno = :rcv_cavno, ");
        sql.append("rcv_flag  = :rcv_flag , ");
        sql.append("rcv_flag_out  = :rcv_flag_out , ");
        sql.append("rcv_flag_print  = :rcv_flag_print , ");
        sql.append("rcv_label_flagscan  = :rcv_label_flagscan , ");
        sql.append("rcv_link_no  = :new_rcv_link_no , ");
        sql.append("rcv_link_rev_no  = :rcv_link_rev_no , ");
        sql.append("rcv_part_code  = :rcv_part_code , ");
        sql.append("rcv_qty_of_box  = :rcv_qty_of_box , ");
        sql.append("rcv_qtybalance  = :rcv_qtybalance , ");
        sql.append("rcv_qtyprint  = :rcv_qtyprint , ");
        sql.append("rcv_qtyrej = :rcv_qtyrej, ");
        sql.append("rcv_qtyuai = :rcv_qtyuai, ");
        sql.append("rcv_remark = :rcv_remark, ");
        sql.append("rcv_runing = :rcv_runing, ");
        sql.append("rcv_date = :rcv_date, ");
        sql.append("rcv_time = :rcv_time, ");
        sql.append("rcv_emp_code = :rcv_emp_code, ");
        sql.append("rcv_locate_code = :rcv_locate_code, ");
        sql.append("rcv_inv = :rcv_inv, ");
        sql.append("rcv_user = :rcv_user, ");
        sql.append("rcv_unit = :rcv_unit, ");
        sql.append("rcv_pono = :rcv_pono, ");
        sql.append("cust_pn = :cust_pn, ");
        sql.append("dwg_no = :dwg_no, ");
        sql.append("rcv_lot_size = :rcv_lot_size, ");
        sql.append("locate_name = :locate_name, ");
        sql.append("model_code = :model_code, ");
        sql.append("model_name = :model_name, ");
        sql.append("group_code = :group_code, ");
        sql.append("rcv_vd_code = :rcv_vd_code, ");
        sql.append("vd_name = :vd_name, ");
        sql.append("rcv_plan_qtty = :rcv_qty_of_box, ");
        sql.append("rcv_result_qtty = 0.0, ");
        sql.append("rcv_remain_qtty = :rcv_qty_of_box, ");
        sql.append("received_flg = 0, ");
        sql.append("deleted_flg = 0, ");
        sql.append("user_id = :user_id, ");
        sql.append("program_id = :program_id, ");
        sql.append("modified_datetime = NULL, ");
        sql.append("created_datetime = NOW(); ");
        SqlParameterSource[] params = SqlParameterSourceUtils.createBatch(entityList.toArray());
        return namedParameterJdbcTemplate.batchUpdate(sql.toString(), params);
    }
    
    public int[] updateRcv(List<ReceivingModel> entityList) {
        StringBuilder sql = new StringBuilder();		
    	sql.append("UPDATE receiving_data SET ");
        sql.append("rcv_run_id = :rcv_run_id, ");
        sql.append("part_code = :part_code, ");
        sql.append("p_order_no = :p_order_no, ");
        sql.append("rcv_cavbox = :rcv_cavbox, ");
        sql.append("rcv_cavno = :rcv_cavno, ");
        sql.append("rcv_flag  = :rcv_flag , ");
        sql.append("rcv_flag_out  = :rcv_flag_out , ");
        sql.append("rcv_flag_print  = :rcv_flag_print , ");
        sql.append("rcv_label_flagscan  = :rcv_label_flagscan , ");
        sql.append("rcv_part_code  = :rcv_part_code , ");
        sql.append("rcv_qty_of_box  = :rcv_qty_of_box , ");
        sql.append("rcv_qtybalance  = :rcv_qtybalance , ");
        sql.append("rcv_qtyprint  = :rcv_qtyprint , ");
        sql.append("rcv_qtyrej = :rcv_qtyrej, ");
        sql.append("rcv_qtyuai = :rcv_qtyuai, ");
        sql.append("rcv_remark = :rcv_remark, ");
        sql.append("rcv_runing = :rcv_runing, ");
        sql.append("rcv_date = :rcv_date, ");
        sql.append("rcv_time = :rcv_time, ");
        sql.append("rcv_emp_code = :rcv_emp_code, ");
        sql.append("rcv_locate_code = :rcv_locate_code, ");
        sql.append("rcv_inv = :rcv_inv, ");
        sql.append("rcv_user = :rcv_user, ");
        sql.append("rcv_unit = :rcv_unit, ");
        sql.append("rcv_pono = :rcv_pono, ");
        sql.append("cust_pn = :cust_pn, ");
        sql.append("dwg_no = :dwg_no, ");
        sql.append("rcv_lot_size = :rcv_lot_size, ");
        sql.append("locate_name = :locate_name, ");
        sql.append("model_code = :model_code, ");
        sql.append("model_name = :model_name, ");
        sql.append("group_code = :group_code, ");
        sql.append("rcv_vd_code = :rcv_vd_code, ");
        sql.append("vd_name = :vd_name, ");
        sql.append("rcv_plan_qtty = :rcv_plan_qtty, ");
        sql.append("rcv_result_qtty = :rcv_result_qtty, ");
        sql.append("rcv_remain_qtty = :rcv_remain_qtty, ");
        sql.append("user_id = :user_id, ");
        sql.append("program_id = :program_id, ");
        sql.append("modified_datetime = NOW() ");
        sql.append("WHERE rcv_link_no = :rcv_link_no AND rcv_link_rev_no = :rcv_link_rev_no; \n");
        SqlParameterSource[] params = SqlParameterSourceUtils.createBatch(entityList.toArray());
        return namedParameterJdbcTemplate.batchUpdate(sql.toString(), params);
    }
    
    public int[] saveKtg(List<KittingModel> entityList) {
        StringBuilder sql = new StringBuilder();		
        sql.append("INSERT INTO kitting_data SET ");
        sql.append("id = :id, ");
        sql.append("rfid_no = :rfid_no, ");
		sql.append("material_slip = :material_slip , ");
        sql.append("storage_location_sap = :storage_location_sap, ");
        sql.append("posting_date = :posting_date, ");
        sql.append("dcument_date = :dcument_date, ");
        sql.append("user_login  = :user_login , ");
        sql.append("kitting_no  = :kitting_no , ");
        sql.append("part_group  = :part_group, ");
        sql.append("part_code  = :part_code , ");
        sql.append("qty  = :qty , ");
        sql.append("shift  = :shift , ");
        sql.append("pd_receive  = :pd_receive , ");
        sql.append("remarks  = :remarks , ");
        sql.append("types  = :types , ");
        sql.append("product = :product, ");
        sql.append("model = :model, ");
        sql.append("department_requested = :department_requested, ");
        sql.append("name_request = :name_request, ");
        sql.append("name_approved = :name_approved, ");
        sql.append("created_at = :created_at, ");
        sql.append("approved_status = :approved_status, ");
        sql.append("approved_datetime = :approved_datetime, ");
        sql.append("item_no = :item_no, ");
        sql.append("part_name = :part_name, ");
        sql.append("qty_requested = :qty_requested, ");
        sql.append("remark = :remark, ");
        sql.append("rev = :rev, ");
        sql.append("issued_flg = 0, ");
        sql.append("deleted_flg = 0, ");
        sql.append("user_id = :userId, ");
        sql.append("program_id = :programId, ");
        sql.append("modified_datetime = NULL, ");
        sql.append("created_datetime = now() ");
        sql.append("ON DUPLICATE KEY UPDATE ");
		sql.append("id = :id, ");
		sql.append("material_slip = :material_slip , ");
		sql.append("storage_location_sap = :storage_location_sap, ");
		sql.append("posting_date = :posting_date, ");
		sql.append("dcument_date = :dcument_date, ");
		sql.append("user_login  = :user_login , ");
		sql.append("kitting_no  = :kitting_no , ");
		sql.append("part_group  = :part_group, ");
		sql.append("part_code  = :part_code , ");
		sql.append("qty  = :qty , ");
		sql.append("shift  = :shift , ");
		sql.append("pd_receive  = :pd_receive , ");
		sql.append("remarks  = :remarks , ");
		sql.append("types  = :types , ");
		sql.append("product = :product, ");
		sql.append("model = :model, ");
		sql.append("department_requested = :department_requested, ");
		sql.append("name_request = :name_request, ");
		sql.append("name_approved = :name_approved, ");
		sql.append("created_at = :created_at, ");
		sql.append("approved_status = :approved_status, ");
		sql.append("approved_datetime = :approved_datetime, ");
        sql.append("item_no = :item_no, ");
        sql.append("part_name = :part_name, ");
        sql.append("qty_requested = :qty_requested, ");
        sql.append("remark = :remark, ");
        sql.append("rev = :rev, ");
        sql.append("deleted_flg = 0, ");
        sql.append("user_id = :userId, ");
        sql.append("program_id = :programId, ");
        sql.append( "modified_datetime = now() ");
        SqlParameterSource[] params = SqlParameterSourceUtils.createBatch(entityList.toArray());
        return namedParameterJdbcTemplate.batchUpdate(sql.toString(), params);
    }
    
    public StringBuilder selectDataFromTrn(String impNo){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT trn.* \n");
        sql.append("FROM trn_import_data AS trn\n");
        sql.append("WHERE trn.row_no > 1 AND trn.imp_no = '"+impNo+"' ");
        return sql;
    }
    
    public StringBuilder selectReceivingDataFromTrn(String impNo){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT trn.* \n");
        sql.append("FROM trn_import_data AS trn \n");
        sql.append("LEFT OUTER JOIN receiving_data AS rcv ON rcv.rcv_no = trn.column1 and rcv.rcv_runing = trn.column17 \n");
        sql.append("and rcv.part_code = trn.column29 AND rcv.deleted_flg = 0 AND rcv.rcv_link_no = trn.column8 \n");
        sql.append("WHERE trn.row_no > 1 AND rcv.rcv_no IS NOT NULL AND trn.imp_no = '"+impNo+"' ");
        sql.append("GROUP BY trn.column29 , trn.column8 \n");
        return sql;
    }
    
    public StringBuilder selectKittingDataFromTrn(String impNo){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT trn.* \n");
        sql.append("FROM trn_import_data AS trn\n");
        sql.append("LEFT OUTER JOIN kitting_data AS ktg ON ktg.kitting_no = trn.column7 and ktg.part_code = trn.column9 and ktg.id = trn.column1 AND ktg.deleted_flg = 0 \n");
        sql.append("WHERE trn.row_no > 1 AND ktg.kitting_no IS NOT NULL AND trn.imp_no = '"+impNo+"' ");
        return sql;
    }
    
    public ReceivingModel getDataReceiving(String rcv_link_no){
        String sql = selectDataReceivingSql().append("AND rcv.rcv_link_no = ? ORDER BY rcv.rcv_link_rev_no LIMIT 1 \n").toString();
        if(jdbcTemplate.queryForObject(MySqlUtil.rowCountSql(sql), Integer.class, rcv_link_no) > 0){
            return jdbcTemplate.queryForObject(sql.toString(), new BeanPropertyRowMapper<>(ReceivingModel.class), rcv_link_no);
        }
        return null;
    }
    
    private StringBuilder selectDataReceivingSql(){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT rcv.* \n");
        sql.append("FROM receiving_data AS rcv \n");
        sql.append("WHERE rcv.deleted_flg = 0 ");
        return sql;
    }
    
    public ReceivingModel selectRcvData(String rcv_link_no){
        StringBuilder sql = new StringBuilder(" \n");
        sql.append("SELECT rcv.rcv_link_no, rcv.rcv_link_rev_no, pur.p_order_no, rcv.rfid_no, rcv.part_code, rcv.received_flg, \n");
        sql.append("rcv.rcv_qty_of_box, rcv.rcv_plan_qtty, rcv.rcv_result_qtty, rcv.rcv_remain_qtty, pur.proc_cd, pur.delivery_place, \n");
        sql.append("res.p_result_lot_no AS lotNo \n");
        sql.append("FROM receiving_data AS rcv \n");
        sql.append("LEFT OUTER JOIN pur_data AS pur ON pur.p_order_no = rcv.p_order_no \n");
        sql.append("LEFT OUTER JOIN pur_result AS res ON pur.p_order_no = res.p_order_no \n");
        sql.append("WHERE rcv.deleted_flg = 0 AND pur.p_order_no IS NOT NULL \n");
        sql.append("AND rcv.rcv_link_no = ? \n");
        sql.append("ORDER BY rcv.rcv_link_rev_no DESC LIMIT 1 \n");
        if(jdbcTemplate.queryForObject(MySqlUtil.rowCountSql(sql), Integer.class, rcv_link_no) > 0){
            return jdbcTemplate.queryForObject(sql.toString(), new BeanPropertyRowMapper<>(ReceivingModel.class), rcv_link_no);
        }else return null;
    }
    
    public int deletePurData(ReceivingModel data){
        String sql = "DELETE FROM pur_data WHERE p_order_no = :p_order_no \n";
        return namedParameterJdbcTemplate.update(sql.toString(), new BeanPropertySqlParameterSource(data));
    }
    
    public int[] updatePurResult(List<PurchasePlanEntity> entityList) {
        StringBuilder sql = new StringBuilder();		
        sql.append("UPDATE pur_result SET ");
        sql.append("delivery_place = :delivery_place, ");
		sql.append("WHERE p_order_no = :p_order_no AND p_order_br_no = :p_order_br_no ");			
        SqlParameterSource[] params = SqlParameterSourceUtils.createBatch(entityList.toArray());
        return namedParameterJdbcTemplate.batchUpdate(sql.toString(), params);
    }
}