package th.co.pentasol.pcs.purchase.daoimpl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.sql.DataSource;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;
import org.springframework.stereotype.Component;

import th.co.pentasol.pcs.purchase.entity.AdjustStockEntity;
import th.co.pentasol.pcs.purchase.entity.PurchasePlanEntity;
import th.co.pentasol.pcs.purchase.model.AdjustStockModel;
import th.co.pentasol.pcs.purchase.model.KittingModel;
import th.co.pentasol.pcs.purchase.model.ReceivingModel;
import th.co.pentasol.pcs.purchase.model.request.PurchaseFilterModel;
import th.co.pentasol.pcs.purchase.util.ConstantsUtil;
import th.co.pentasol.pcs.purchase.util.DateTimeUtil;
import th.co.pentasol.pcs.purchase.util.MySqlUtil;
import th.co.pentasol.pcs.purchase.util.SqlUtil;
import th.co.pentasol.pcs.purchase.util.Util;

@Component
public class PurchaseDaoImpl{
    NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    JdbcTemplate jdbcTemplate;

    public PurchaseDaoImpl(DataSource dataSource) {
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
    
    public ReceivingModel getDataReceiving(String rcv_no,String rcv_link_no){
        String sql = selectDataReceivingSql().append("AND rcv.rcv_no = ? AND rcv.rcv_link_no = ? ORDER BY rcv.rcv_link_rev_no LIMIT 1 \n").toString();
        if(jdbcTemplate.queryForObject(MySqlUtil.rowCountSql(sql), Integer.class, rcv_no,rcv_link_no) > 0){
            return jdbcTemplate.queryForObject(sql.toString(), new BeanPropertyRowMapper<>(ReceivingModel.class), rcv_no,rcv_link_no);
        }
        return null;
    }
    
    private StringBuilder selectDataReceivingSql(){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT rcv.* \n");
        sql.append("FROM receiving_data as rcv \n");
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
    
    public Long countByFilter(PurchaseFilterModel filter){
    	if(Util.isNotEmpty(filter.getSearch())) filter.setSearch(SqlUtil.valueLike(filter.getSearch()));
        return namedParameterJdbcTemplate.queryForObject(SqlUtil.rowCountSql(selectListReceivingSql(true, filter)),
                new BeanPropertySqlParameterSource(filter),
                Long.class);
    }
    
    private StringBuilder selectListReceivingSql(boolean count, PurchaseFilterModel filter){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT rcv.* \n");
        sql.append("FROM receiving_data AS rcv \n");
        sql.append("WHERE rcv.deleted_flg = 0 ");
        if(!Objects.isNull(filter)){
            sql.append(Util.isNotEmpty(filter.getSearch()) ? "AND (rcv.rcv_no LIKE :search OR rcv.part_code LIKE :search OR rcv.rcv_link_no LIKE :search) " : "");
            sql.append(Util.isNotEmpty(filter.getRcv_no()) ? "AND rcv.rcv_no = :rcv_no " : "");
            sql.append(Util.isNotEmpty(filter.getPart_code()) ? "AND rcv.part_code = :part_code " : "");
            sql.append(Util.isNotEmpty(filter.getFrom_date()) ? "AND DATE_FORMAT(SUBSTR(rcv.rcv_date,1,10),'%Y-%m-%d') >= :from_date " : "");
            sql.append(Util.isNotEmpty(filter.getFrom_time()) ? "AND TIME(rcv_time) >= TIME(:from_time) " : "");
            sql.append(Util.isNotEmpty(filter.getTo_date()) ? "AND DATE_FORMAT(SUBSTR(rcv.rcv_date,1,10),'%Y-%m-%d') <= :to_date " : "");
            sql.append(Util.isNotEmpty(filter.getTo_time()) ? "AND TIME(rcv_time) <= TIME(:to_time)" : "");
            if(!count) {
            	if(filter.getSortBy().equals("")) {
            		filter.setSortBy("modified_datetime");	
            		filter.setAscOrder(false);
            	}
            	sql.append(SqlUtil.limit(getReceivingColumnOrderBy(filter), filter.getPageNo(), filter.getPageSize()));
            }
        }
        return sql;
    }
    
    public List<ReceivingModel> findAllByFilter(PurchaseFilterModel filter){
    	if(Util.isNotEmpty(filter.getSearch())) filter.setSearch(SqlUtil.valueLike(filter.getSearch()));
        try {
            return namedParameterJdbcTemplate.query(selectListReceivingSql(false, filter).toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(ReceivingModel.class));
        }catch (EmptyResultDataAccessException ignored){
            return new ArrayList<>();
        }
    }
    
    public Long countKittingByFilter(PurchaseFilterModel filter){
        if(Util.isNotEmpty(filter.getSearch())) filter.setSearch(SqlUtil.valueLike(filter.getSearch()));
        return namedParameterJdbcTemplate.queryForObject(SqlUtil.rowCountSql(selectListKittingSql(true, filter)),
                new BeanPropertySqlParameterSource(filter),
                Long.class);
    }
    
    private StringBuilder selectListKittingSql(boolean count, PurchaseFilterModel filter){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT ktg.kitting_no, IFNULL(ktg.rfid_no,(SELECT GROUP_CONCAT(rfid_no) FROM kitting_data WHERE kitting_no = ktg.kitting_no \n"); 
        sql.append("AND part_code = ktg.part_code AND rev_no > 0)) AS rfid_no, ktg.rfid_box, ktg.part_code, ktg.material_slip, \n");
        sql.append("ktg.storage_location_sap, ktg.qty_requested, ktg.part_group, ktg.created_at, ktg.user_id \n");
        sql.append("FROM kitting_data as ktg \n"); 
        sql.append("WHERE ktg.deleted_flg = 0 AND ktg.rev_no = 0\n");
        if(!Objects.isNull(filter)){
            sql.append(Util.isNotEmpty(filter.getSearch()) ? "AND (ktg.kitting_no LIKE :search OR ktg.part_code LIKE :search OR ktg.rfid_box LIKE :search) " : "");
            sql.append(Util.isNotEmpty(filter.getKitting_no()) ? "AND ktg.kitting_no LIKE :kitting_no " : "");
            sql.append(Util.isNotEmpty(filter.getPart_code()) ? "AND ktg.part_code = :part_code " : "");
            sql.append(Util.isNotEmpty(filter.getFrom_date()) ? "AND DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y-%m-%d') >= :from_date " : "");
            sql.append(Util.isNotEmpty(filter.getFrom_time()) ? "AND TIME(SUBSTR(ktg.created_at,12,8)) >= TIME(:from_time) " : "");
            sql.append(Util.isNotEmpty(filter.getTo_date()) ? "AND DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y-%m-%d') <= :to_date " : "");
            sql.append(Util.isNotEmpty(filter.getTo_time()) ? "AND TIME(SUBSTR(ktg.created_at,12,8)) <= TIME(:to_time)" : "");
            if(!count) {
            	if(filter.getSortBy().equals("")) {
            		filter.setSortBy("modified_datetime");	
            		filter.setAscOrder(false);
            	}
            	sql.append(SqlUtil.limit(getKittingColumnOrderBy(filter), filter.getPageNo(), filter.getPageSize()));
            }
        }
        return sql;
    }
    
    public List<KittingModel> findAllKittingByFilter(PurchaseFilterModel filter){
    	if(Util.isNotEmpty(filter.getSearch())) filter.setSearch(SqlUtil.valueLike(filter.getSearch()));
        try {
            return namedParameterJdbcTemplate.query(selectListKittingSql(false, filter).toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(KittingModel.class));
        }catch (EmptyResultDataAccessException ignored){
            return new ArrayList<>();
        }
    }
    
    private String getReceivingColumnOrderBy(PurchaseFilterModel filter){
        Map<String, String> columns = Map.of(
                "rcv_no", "rcv.rcv_no",
                "rcv_link_no", "rcv.rcv_link_no",
                "rcv_part_code", "rcv.part_code",
                "rcv_run_id","rcv.rcv_run_id",
                "rcv_runing","rcv.rcv_runing",
                "rcv_date","rcv.rcv_date",
                "rcv_time","rcv.rcv_time",
                "place_code", "rcv.place_code",
                "rcv_vd_code", "rcv.rcv_vd_code",
                "modified_datetime", "IFNULL(rcv.modified_datetime, rcv.created_datetime)"
        );
        return columns.get(filter.getSortBy()) + " " + (filter.isAscOrder() ? ConstantsUtil.ORDERING.ASC : ConstantsUtil.ORDERING.DESC);
    }
    
    private String getKittingColumnOrderBy(PurchaseFilterModel filter){
        Map<String, String> columns = Map.of(
                "kitting_no", "ktg.kitting_no",
                "part_code","ktg.part_code",
                "rfid_box","ktg.rfid_box",
                "material_slip","ktg.material_slip",
                "created_date","DATE(SUBSTR(created_at,1,10))",
                "created_time","TIME(SUBSTR(created_at,12,8))",
                "modified_datetime", "IFNULL(ktg.modified_datetime, ktg.created_datetime)"
        );
        return columns.get(filter.getSortBy()) + " " + (filter.isAscOrder() ? ConstantsUtil.ORDERING.ASC : ConstantsUtil.ORDERING.DESC);
    }
    
    public Long countExportByFilter(PurchaseFilterModel filter){
        return namedParameterJdbcTemplate.queryForObject(SqlUtil.rowCountSql(selectListExportSql(true, filter)),
                new BeanPropertySqlParameterSource(filter),
                Long.class);
    }
    
    private StringBuilder selectListExportSql(boolean count, PurchaseFilterModel filter){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT ktg.id, IF(ktg.rev_no != 0,0,ktg.rev_no) AS rev_no, ktg.kitting_no, ktg.item_no,ktg.part_code, \n");
        sql.append("IF(ktg.rev_no != 0,(SELECT qty_requested FROM kitting_data WHERE kitting_no = ktg.kitting_no AND id = ktg.id AND part_code = ktg.part_code \n");
        sql.append("AND rev_no = 0),ktg.qty_requested) AS qty_requested, item.item_nm1 AS part_name, \n");
        sql.append("ktg.material_slip,ktg.qty, ktg.user_id, ktg.created_at, ktg.remarks, ktg.model, ktg.part_group, ktg.types,ktg.pd_receive, \n");
        sql.append("item.item_group_3_div AS dwg_no,item.item_group_2_div AS product, \n");
        sql.append("IFNULL((SELECT GROUP_CONCAT(t.rcv_link_no) FROM rfid_tag AS t \n");
        sql.append("INNER JOIN kitting_data AS k ON k.rfid_no = t.rfid_no AND k.deleted_flg = 0 \n"); 
        sql.append("WHERE t.deleted_flg = 0 AND k.kitting_no = ktg.kitting_no AND k.item_no = ktg.item_no AND k.rev_no > 0 \n");
        sql.append("GROUP BY k.kitting_no,k.item_no),rfid.rcv_link_no) AS issued_from_tag, \n");
        sql.append("IF(rcv.received_flg IS NULL AND ktg.issued_flg = 1,(SELECT r.group_code FROM kitting_data AS k \n"); 
        sql.append("INNER JOIN receiving_data AS r ON r.rfid_no = k.rfid_no AND r.deleted_flg = 0 \n"); 
        sql.append("WHERE k.kitting_no = ktg.kitting_no AND k.part_code = ktg.part_code AND k.rev_no = 1),rcv.group_code) AS group_code, \n");
        sql.append("IF(rcv.received_flg IS NULL AND ktg.issued_flg = 1,(SELECT r.rcv_inv FROM kitting_data AS k \n"); 
        sql.append("INNER JOIN receiving_data AS r ON r.rfid_no = k.rfid_no AND r.deleted_flg = 0 \n"); 
        sql.append("WHERE k.kitting_no = ktg.kitting_no AND k.part_code = ktg.part_code AND k.rev_no = 1),rcv.rcv_inv) AS rcv_inv, \n");
        sql.append("IF(rcv.vd_name IS NULL AND ktg.issued_flg = 1,(SELECT r.vd_name FROM kitting_data AS k \n"); 
        sql.append("INNER JOIN receiving_data AS r ON r.rfid_no = k.rfid_no AND r.deleted_flg = 0 \n"); 
        sql.append("WHERE k.kitting_no = ktg.kitting_no AND k.part_code = ktg.part_code AND k.rev_no = 1),rcv.vd_name) AS vd_name, \n");
        sql.append("IFNULL(IF(ktg.issued_flg = 1,1,rcv.received_flg),0) AS received_flg, \n");
        sql.append("IF(res.user_id IS NULL AND ktg.issued_flg = 1,(SELECT p.user_id FROM kitting_data AS k \n"); 
        sql.append("INNER JOIN receiving_data AS r ON r.rfid_no = k.rfid_no AND r.deleted_flg = 0 \n"); 
        sql.append("INNER JOIN pur_result AS p ON p.p_order_no = r.p_order_no \n");
        sql.append("WHERE k.kitting_no = ktg.kitting_no AND k.part_code = ktg.part_code AND k.rev_no = 1),res.user_id) AS received_user, \n");
        sql.append("IF(res.p_result_date IS NULL AND ktg.issued_flg = 1,(SELECT p.p_result_date FROM kitting_data AS k \n"); 
        sql.append("INNER JOIN receiving_data AS r ON r.rfid_no = k.rfid_no AND r.deleted_flg = 0 \n"); 
        sql.append("INNER JOIN pur_result AS p ON p.p_order_no = r.p_order_no \n");
        sql.append("WHERE k.kitting_no = ktg.kitting_no AND k.part_code = ktg.part_code AND k.rev_no = 1),res.p_result_date) AS received_date, \n");
        sql.append("IF(res.p_result_time_act IS NULL AND ktg.issued_flg = 1,(SELECT p.p_result_time_act FROM kitting_data AS k \n"); 
        sql.append("INNER JOIN receiving_data AS r ON r.rfid_no = k.rfid_no AND r.deleted_flg = 0 \n"); 
        sql.append("INNER JOIN pur_result AS p ON p.p_order_no = r.p_order_no \n");
        sql.append("WHERE k.kitting_no = ktg.kitting_no AND k.part_code = ktg.part_code AND k.rev_no = 1),res.p_result_time_act) AS received_time, \n");
        sql.append("IFNULL(ktg.issued_flg,0) AS issued_flg,move.user_id AS issued_user,move.issued_date,move.issued_time, \n");
        sql.append("IFNULL(box_h.box_flg,0) AS wh_flg,box_h.wh_user,box_h.box_date AS wh_date,box_h.box_time AS wh_time, \n");
        sql.append("(SELECT reason FROM move_ng WHERE kitting_no = ktg.kitting_no AND part_code = ktg.part_code AND item_no = ktg.item_no AND menu = 'W/H Sending') AS wh_remark, \n");
        sql.append("(SELECT reason FROM move_ng WHERE kitting_no = ktg.kitting_no AND part_code = ktg.part_code AND item_no = ktg.item_no AND menu = 'PD Receiving') AS pd_remark, \n");
        sql.append("IFNULL(box_h.received_flg,0) AS pd_flg,box_h.pd_user,box_h.received_date AS pd_date,box_h.received_time AS pd_time \n"); 
        sql.append("FROM kitting_data AS ktg \n"); 
        sql.append("INNER JOIN m_items AS item ON item.item_cd = ktg.part_code \n"); 
        sql.append("INNER JOIN rfid_tag AS rfid ON rfid.rfid_no = ktg.rfid_no \n"); 
        sql.append("INNER JOIN receiving_data AS rcv ON rcv.rcv_link_no = rfid.rcv_link_no AND rcv.deleted_flg = 0 \n"); 
        sql.append("INNER JOIN pur_result AS res ON res.p_order_no = rcv.p_order_no \n"); 
        sql.append("INNER JOIN st_move AS move ON move.item_cd = ktg.part_code AND move.lot_no = ktg.id \n");
        sql.append("INNER JOIN rfid_box_header AS box_h ON box_h.rfid_no = ktg.rfid_box \n");
        sql.append("WHERE ktg.issued_flg = 1 AND box_h.box_date IS NOT NULL \n");
        if(!Objects.isNull(filter)){ 
        	boolean hasfilter = false;
    	 	if(!Util.isNullValue(filter.getBox_from_date())) {
    	 		sql.append("AND DATE_FORMAT(box_h.box_date,'%Y-%m-%d') >= DATE_FORMAT(:box_from_date ,'%Y-%m-%d') \n");
    	 		hasfilter = true;
    	 	}
    	 	if(!Util.isNullValue(filter.getBox_to_date())) {
    	 		sql.append("AND DATE_FORMAT(box_h.box_date,'%Y-%m-%d') <= DATE_FORMAT(:box_to_date ,'%Y-%m-%d') \n");
    	 		hasfilter = true;
    	 	}
            if(!Util.isNullValue(filter.getIssued_date_from())) {
            	sql.append("AND DATE_FORMAT(move.issued_date,'%Y-%m-%d') >= DATE_FORMAT(:issued_date_from ,'%Y-%m-%d') \n");
    	 		hasfilter = true;
            }
            if(!Util.isNullValue(filter.getIssued_date_to())) {
            	sql.append("AND DATE_FORMAT(move.issued_date,'%Y-%m-%d') <= DATE_FORMAT(:issued_date_to ,'%Y-%m-%d') \n");
    	 		hasfilter = true;
            }
            if(Util.isNotEmpty(filter.getKitting_no())) {
            	sql.append("AND ktg.kitting_no = :kitting_no ");
            	filter.setSortBy("item_no");
    	 		hasfilter = true;
            } 
            if(Util.isNotEmpty(filter.getRcv_link_no())) {
            	sql.append("AND rcv.rcv_link_no = :rcv_link_no ");
    	 		hasfilter = true;
            }
            if(!Util.isNullValue(filter.getFrom_date()) || !Util.isNullValue(filter.getTo_date())) { 
            	if(!Util.isNullValue(filter.getFrom_date())) sql.append("AND DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y-%m-%d') >= DATE_FORMAT(:from_date ,'%Y-%m-%d') \n" );
            	if(!Util.isNullValue(filter.getTo_date())) sql.append("AND DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y-%m-%d') <= DATE_FORMAT(:to_date ,'%Y-%m-%d') \n");
        		hasfilter = true;
            }
            if(!hasfilter) {
            	filter.setFrom_date(DateTimeUtil.convertDateToyyyyMMdd(new Date()));
            	filter.setTo_date(filter.getFrom_date());
            }
            if(!Util.isNullValue(filter.getFrom_date())) sql.append("AND DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y-%m-%d') >= DATE_FORMAT(:from_date ,'%Y-%m-%d') \n" );
            if(!Util.isNullValue(filter.getTo_date())) sql.append("AND DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y-%m-%d') <= DATE_FORMAT(:to_date ,'%Y-%m-%d') \n");
            sql.append("GROUP BY ktg.kitting_no,ktg.part_code,ktg.item_no \n");
            if(!Util.isNullValue(filter.getReceived_flg()) && filter.getReceived_flg().booleanValue()) sql.append("AND IFNULL(rcv.received_flg,0) = 1 ");
            if(!Util.isNullValue(filter.getIssued_flg()) && filter.getIssued_flg().booleanValue()) sql.append("AND IFNULL(ktg.issued_flg,0) = 1 ");
            if(!Util.isNullValue(filter.getWh_flg()) && filter.getWh_flg().booleanValue()) sql.append("AND IFNULL(box_h.box_flg,0) = 1 ");
            if(!Util.isNullValue(filter.getPd_flg()) && filter.getPd_flg().booleanValue()) sql.append("AND IFNULL(box_h.received_flg,0) = 1 ");
            if(!count) {
            	if(!Util.isNullValue(filter.getSortBy())) {
            		if(filter.getSortBy().equals("")) {
                		filter.setSortBy("modified_datetime");	
                		filter.setAscOrder(false);
                	}
                	sql.append(SqlUtil.limit(getExportColumnOrderBy(filter), filter.getPageNo(), filter.getPageSize()));
            	}
            }else sql.append("ORDER BY ktg.kitting_no,ktg.item_no ASC \n"); 
        }
        return sql;
    }
    
    public List<KittingModel> findAllExportByFilter(PurchaseFilterModel filter){
    	if(Util.isNotEmpty(filter.getSearch())) filter.setSearch(SqlUtil.valueLike(filter.getSearch()));
        try {
            return namedParameterJdbcTemplate.query(selectListExportSql(false, filter).toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(KittingModel.class));
        }catch (EmptyResultDataAccessException ignored){
            return new ArrayList<>();
        }
    }
    
    private String getExportColumnOrderBy(PurchaseFilterModel filter){
        Map<String, String> columns = Map.of(
                "kitting_no", "ktg.kitting_no",
                "item_no", "ktg.item_no",
                "id", "ktg.id",
                "dwg_no","item.item_group_3_div",
                "vd_name","rcv.vd_name",
                "created_date","DATE(SUBSTR(created_at,1,10))",
                "created_time","TIME(SUBSTR(created_at,12,8))",
                "modified_datetime", "IFNULL(ktg.modified_datetime, ktg.created_datetime)"
        );
        return columns.get(filter.getSortBy()) + " " + (filter.isAscOrder() ? ConstantsUtil.ORDERING.ASC : ConstantsUtil.ORDERING.DESC);
    }
    
    public String sqlPicking(PurchaseFilterModel filter){
    	StringBuilder sql = new StringBuilder();
    	System.out.println("==============================REPORT SQL==============================");
    	sql.append("SELECT report.part_code, report.part_name, report.batch, report.kitting_no, \n");
    	sql.append("report.rcv_link_no, report.material_slip, report.rcv_inv, report.rcv_pono, \n");
    	sql.append("report.rcv_vd_code, report.qty_requested, report.inout_date_act, report.inout_time_act, \n");
    	sql.append("IF(report.movement_type = report.storage_location_sap,'MT30', \n");
    	sql.append("IF(report.movement_type = 'M011','MT40', \n");
    	sql.append("IF(report.movement_type = 'D002','MT50','MT20'))) AS movement_type, \n");
    	sql.append("report.created_date, report.created_time, locate_from, locate_to \n");
    	sql.append("FROM ( \n");
    	sql.append("SELECT ktg.part_code, ktg.part_name, ('X') AS  batch, ktg.kitting_no, \n");
    	sql.append("rcv.rcv_link_no, ktg.id, in_out.inout_date_act, in_out.inout_time_act, \n");
    	sql.append("DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y/%m/%d') AS created_date, \n");
    	sql.append("SUBSTR(ktg.created_at,12,10) AS created_time, rcv.rcv_inv, \n");
    	sql.append("IFNULL(rcv.rcv_pono,'') AS rcv_pono, IFNULL(rcv.rcv_vd_code,'') AS rcv_vd_code, \n");
    	sql.append("ktg.qty_requested, IFNULL(ktg.material_slip,'') AS material_slip, ktg.storage_location_sap, \n");
    	sql.append("(SELECT s.src_place_cd FROM st_move AS s INNER JOIN kitting_data AS k ON k.part_code = s.item_cd AND k.id = s.lot_no \n");
    	sql.append("WHERE k.kitting_no = ktg.kitting_no AND k.id = ktg.id AND k.part_code = ktg.part_code AND k.rev_no = ktg.rev_no \n"); 
    	sql.append("ORDER BY s.created_datetime DESC LIMIT 1) AS movement_type, \n");
    	sql.append("(SELECT src_place_cd FROM st_move AS s WHERE s.lot_no = ktg.id AND s.item_cd = ktg.part_code \n");
    	sql.append("ORDER BY s.created_datetime DESC LIMIT 1) AS locate_from, \n");
    	sql.append("(SELECT place_cd FROM st_move AS s WHERE s.lot_no = ktg.id AND s.item_cd = ktg.part_code \n");
    	sql.append("ORDER BY s.created_datetime DESC LIMIT 1) AS locate_to \n");
    	sql.append("FROM kitting_data AS ktg \n");
    	sql.append("LEFT OUTER JOIN rfid_tag AS rfid ON rfid.rfid_no = ktg.rfid_no \n");
    	sql.append("LEFT OUTER JOIN rfid_box_header AS box ON box.rfid_no = ktg.rfid_box AND box.box_flg = 1 \n");
    	sql.append("INNER JOIN receiving_data AS rcv ON rcv.rcv_link_no = rfid.rcv_link_no AND rcv.deleted_flg = 0 \n");
    	sql.append("AND ktg.part_code = rcv.part_code AND rcv.received_flg = 1 \n");
    	sql.append("LEFT OUTER JOIN st_lot_inout AS in_out ON in_out.item_cd = ktg.part_code AND in_out.ITEM_CUST_CD = '' \n");
    	sql.append("AND in_out.ITEM_REV_NO = 0 AND LOT_NO = ktg.id AND INOUT_DIV = 51 AND in_out.PLACE_CD = ktg.storage_location_sap \n");
    	sql.append("WHERE ktg.issued_flg = 1 \n");
		if(!Util.isNullValue(filter.getFrom_time()) && !Util.isNullValue(filter.getTo_time())) { // For auto export sap
			if(!Util.isNullValue(filter.getFrom_date())) sql.append("AND DATE_FORMAT(in_out.inout_date_act,'%Y-%m-%d') >= DATE_FORMAT('" + filter.getFrom_date() + "' ,'%Y-%m-%d') \n"); 
	    	if(!Util.isNullValue(filter.getTo_date())) sql.append("AND DATE_FORMAT(in_out.inout_date_act,'%Y-%m-%d') <= DATE_FORMAT('" + filter.getTo_date() + "','%Y-%m-%d') \n"); 
			if(filter.getFrom_time().equals(filter.getTo_time())) {
				sql.append("AND in_out.inout_time_act >= "+filter.getFrom_time()+" AND in_out.inout_time_act <= "+filter.getTo_time()+" \n");
			}else {
				sql.append("AND IF(DATE_FORMAT(SUBSTR(in_out.inout_date_act,1,10),'%Y-%m-%d') = DATE_FORMAT('"+ filter.getFrom_date() +"','%Y-%m-%d'),\n");
				sql.append("in_out.inout_time_act >= "+filter.getFrom_time()+",");
				sql.append("in_out.inout_time_act <= "+filter.getTo_time()+") \n");
			}
		}else { // For manual export
			if(!Util.isNullValue(filter.getFrom_date())) sql.append("AND DATE_FORMAT(ktg.created_at,'%Y-%m-%d') >= DATE_FORMAT('" + filter.getFrom_date() + "' ,'%Y-%m-%d') \n"); 
	    	if(!Util.isNullValue(filter.getTo_date())) sql.append("AND DATE_FORMAT(ktg.created_at,'%Y-%m-%d') <= DATE_FORMAT('" + filter.getTo_date() + "','%Y-%m-%d') \n"); 
			if(!Util.isNullValue(filter.getIssued_date_from())) sql.append("AND DATE_FORMAT(in_out.inout_date_act,'%Y-%m-%d') >= DATE_FORMAT('" + filter.getIssued_date_from() + "' ,'%Y-%m-%d') \n");
	    	if(!Util.isNullValue(filter.getIssued_date_to())) sql.append("AND DATE_FORMAT(in_out.inout_date_act,'%Y-%m-%d') <= DATE_FORMAT('" + filter.getIssued_date_to() + "','%Y-%m-%d') \n");
	    	if(!Util.isNullValue(filter.getBox_from_date())) sql.append("AND DATE_FORMAT(box.box_date,'%Y-%m-%d') >= DATE_FORMAT('" + filter.getBox_from_date() + "' ,'%Y-%m-%d') \n");
    	 	if(!Util.isNullValue(filter.getBox_to_date())) sql.append("AND DATE_FORMAT(box.box_date,'%Y-%m-%d') <= DATE_FORMAT('" + filter.getBox_to_date() + "' ,'%Y-%m-%d') \n");
		}
		sql.append("GROUP BY ktg.kitting_no,ktg.part_code,ktg.item_no,ktg.rev_no \n");
		sql.append("ORDER BY ktg.created_at ASC \n");
		sql.append(") AS report \n");
        System.out.println(sql);
        System.out.println("======================================================================");
    	return sql.toString();
    }
    
    public boolean checkExportPicking(PurchaseFilterModel filter){
    	String sql = sqlPicking(filter);
    	try {
    		return jdbcTemplate.queryForObject(MySqlUtil.rowCountSql(sql), Integer.class) > 0;
    	}catch (EmptyResultDataAccessException ignored){
    		return false;
    	}
    }
    
    public Long countStockByFilter(PurchaseFilterModel filter){
        if(Util.isNotEmpty(filter.getSearch())) filter.setSearch(SqlUtil.valueLike(filter.getSearch()));
        return namedParameterJdbcTemplate.queryForObject(SqlUtil.rowCountSql(selectStockSql(true, filter)),
                new BeanPropertySqlParameterSource(filter),
                Long.class);
    }
    
    private StringBuilder selectStockSql(boolean count, PurchaseFilterModel filter){
    	StringBuilder sql = new StringBuilder("\n");
    	if(filter.getGroupBy().equals("rcv_link_no")) {
    		sql.append("SELECT rcv.rcv_link_no, rcv.rcv_link_rev_no, rcv.rcv_no, rcv.rcv_plan_qtty, rcv.rcv_result_qtty, rcv.part_code AS itemCode , 0 AS itemRevNo, '' AS itemCustCd, \n");
            sql.append("res.proc_cd AS procCode, res.p_result_lot_no AS lotNo, rcv.place_code AS placeCode, rcv.rcv_remain_qtty AS goodStockQtty,rcv.rfid_no \n");
            sql.append("FROM receiving_data AS rcv \n");
            sql.append("INNER JOIN pur_result AS res ON res.p_order_no = rcv.p_order_no \n");
            sql.append("WHERE rcv.deleted_flg = 0 AND rcv.received_flg = 1 AND res.p_order_no IS NOT NULL \n");
            sql.append("AND rcv.rcv_link_rev_no = (SELECT MAX(rcv_link_rev_no) FROM receiving_data WHERE rcv_link_no = rcv.rcv_link_no) \n");
            if(!Objects.isNull(filter)){
                sql.append(Util.isNotEmpty(filter.getSearch()) ? "AND (UPPER(rcv.rcv_no) LIKE UPPER(:search) OR UPPER(rcv.rcv_link_no) LIKE UPPER(:search) " +
                		"OR UPPER(res.p_result_lot_no) LIKE UPPER(:search)) OR UPPER(rcv.part_code) LIKE UPPER(:search)" : "");
                sql.append(Util.isNotEmpty(filter.getRcv_no()) ? "AND rcv.rcv_no LIKE :rcv.rcv_no " : "");
                sql.append(Util.isNotEmpty(filter.getRcv_link_no()) ? "AND rcv.rcv_link_no = :rcv.rcv_link_no " : "");
                sql.append(Util.isNotEmpty(filter.getPart_code()) ? "AND rcv.part_code = :part_code " : "");
                sql.append(Util.isNotEmpty(filter.getPlace_code()) ? "AND rcv.place_code = :place_code " : "");
                sql.append(Util.isNotEmpty(filter.getLot_no()) ? "AND res.p_result_lot_no = :lot_no " : "");
                sql.append(!Util.isNullValue(filter.getHaveStock()) ? (filter.getHaveStock() ? "AND rcv.rcv_remain_qtty > 0 " : "") : "");
                if(!count) {
                	if(filter.getSortBy().equals("")) {
                		filter.setSortBy("modified_datetime");	
                		filter.setAscOrder(false);
                	}
                	if(!Util.isNullValue(filter.getPageNo()) && !Util.isNullValue(filter.getPageSize())) sql.append(SqlUtil.limit(getStockColumnOrderBy(filter), filter.getPageNo(), filter.getPageSize()));
                }
            }
    	}else {
    		sql.append("SELECT lot.item_cd AS itemCode , lot.item_rev_no AS itemRevNo,lot.item_cust_cd AS itemCustCd, \n");
    		sql.append("lot.proc_cd AS procCode,lot.lot_no AS lotNo, lot.work_place_cd AS placeCode, \n");
    		sql.append("IF(lot.first_good_stock_qtty = 0,lot.good_stock_in_qtty,lot.first_good_stock_qtty) AS rcv_plan_qtty, \n");
    		sql.append("lot.next_good_stock_out_qtty AS rcv_result_qtty, lot.good_stock_qtty AS goodStockQtty  \n");
            sql.append("FROM st_lot AS lot \n");
            sql.append("WHERE lot.stock_yyyymm = '999999' AND lot.work_place_cd NOT IN ('R011','M011','L011') ");
    		if(!Objects.isNull(filter)){
                sql.append(Util.isNotEmpty(filter.getSearch()) ? "AND (UPPER(lot.lot_no) LIKE UPPER(:search) OR UPPER(lot.item_cd) LIKE UPPER(:search)) " : "");
                sql.append(Util.isNotEmpty(filter.getPart_code()) ? "AND lot.item_cd = :part_code " : "");
                sql.append(Util.isNotEmpty(filter.getLot_no()) ? "AND lot.lot_no = :lot_no " : "");
                sql.append(Util.isNotEmpty(filter.getPlace_code()) ? "AND lot.work_place_cd = :place_code " : "");
                sql.append(!Util.isNullValue(filter.getHaveStock()) ? (filter.getHaveStock() ? "AND lot.good_stock_qtty > 0 " : "") : "");
        		sql.append("GROUP BY lot.lot_no,lot.item_cd \n");
                if(!count) {
                	if(filter.getSortBy().equals("")) {
                		filter.setSortBy("item_cd");	
                		filter.setAscOrder(false);
                	}
                	if(!Util.isNullValue(filter.getPageNo()) && !Util.isNullValue(filter.getPageSize())) sql.append(SqlUtil.limit(getStockColumnOrderBy(filter), filter.getPageNo(), filter.getPageSize()));
                }
            }
    	}
        
        
        return sql;
    }
    
    public List<AdjustStockEntity> findAllStockByFilter(PurchaseFilterModel filter){
    	if(Util.isNotEmpty(filter.getSearch())) filter.setSearch(SqlUtil.valueLike(filter.getSearch()));
        try {
            return namedParameterJdbcTemplate.query(selectStockSql(false, filter).toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(AdjustStockEntity.class));
        }catch (EmptyResultDataAccessException ignored){
            return new ArrayList<>();
        }
    }
    
    private String getStockColumnOrderBy(PurchaseFilterModel filter){
        Map<String, String> columns = Map.of(
                "rcv_no", "rcv.rcv_no",
                "rcv_link_no", (filter.getGroupBy().equals("rcv_link_no") ? "rcv.rcv_link_no" : "") ,
                "itemCode", (filter.getGroupBy().equals("rcv_link_no") ? "rcv.part_code" : "lot.item_cd") ,
                "lotNo", (filter.getGroupBy().equals("rcv_link_no") ? "res.p_result_lot_no" : "lot.lot_no") ,
                "placeCode", (filter.getGroupBy().equals("rcv_link_no") ? "rcv.place_code" : "lot.work_place_cd") ,
                "modified_datetime", "IFNULL(rcv.modified_datetime, rcv.created_datetime)",
                "item_cd", "lot.item_cd"
        );
        return columns.get(filter.getSortBy()) + " " + (filter.isAscOrder() ? ConstantsUtil.ORDERING.ASC : ConstantsUtil.ORDERING.DESC);
    }
    
    public void insertAdjustIfStockInoutLot(AdjustStockEntity entity) {
    	StringBuilder sql = new StringBuilder();		
		sql.append("INSERT INTO if_stock_inout_lot SET ");
		sql.append("bat_no = :bat_no, ");
		sql.append("mode_div  = :mode_div, ");
		sql.append("bat_sub_no= :bat_sub_no, ");
		sql.append("inout_no = :inout_no, ");
		sql.append("inout_div = :inout_div, ");
		sql.append("place_cd = :place_cd, ");
		sql.append("item_cust_cd = :item_cust_cd, ");
		sql.append("item_cd = :item_cd, ");
		sql.append("item_rev_no = :item_rev_no, ");
		sql.append("proc_cd = :proc_cd, ");
		sql.append("lot_no = :lot_no, ");
		sql.append("division_cd = '01', ");
		sql.append("inout_date = :inout_date, ");
		sql.append("inout_date_act = :inout_date, ");
		sql.append("inout_time_act = :inout_time_act, ");
		sql.append("shift_div = :shift_div, ");
		sql.append("inout_qtty = IF(:inout_div = 81 , :inout_qtty, :inout_ng_qtty), ");
		sql.append("stock_qtty_before = IF(:inout_div = 81 , :good_stock_qtty, :ng_stock_qtty), ");
		sql.append("summary_no = :summary_no, ");
		sql.append("finished_flg = 0, ");
		sql.append("user_id = :user_id, ");
		sql.append("program_id = :program_id, ");
		sql.append("created_datetime = NOW(); ");	
		BeanPropertySqlParameterSource params = new BeanPropertySqlParameterSource(entity);
        namedParameterJdbcTemplate.update(sql.toString(), params);
    }
    
    public void insertStAdjust(AdjustStockEntity entity) {
    	StringBuilder sql = new StringBuilder();		
		sql.append("INSERT INTO st_adjust SET ");
		sql.append("summary_no = :summary_no, ");
		sql.append("adjust_date  = :inout_date, ");
		sql.append("adjust_time = :inout_time_act, ");
		sql.append("adjust_type  = :adjust_type, ");		
		sql.append("inout_div = :inout_div, ");
		sql.append("place_cd = :place_cd, ");
		sql.append("proc_cd = :proc_cd, ");
		sql.append("item_cust_cd = :item_cust_cd, ");
		sql.append("item_cd = :item_cd, ");
		sql.append("item_rev_no = :item_rev_no, ");		
		sql.append("lot_no = :lot_no, ");
		sql.append("line_no = :line_no, ");		
		sql.append("stock_qtty_before = :stock_qtty_before, ");
		sql.append("adjust_qtty = :adjust_qtty, ");
		sql.append("inout_qtty = :inout_qtty, ");						
		sql.append("current_stock_qtty = :current_stock_qtty, ");
		sql.append("user_id = :user_id, ");
		sql.append("program_id = :program_id, ");
		sql.append("created_datetime = NOW(); ");		
		BeanPropertySqlParameterSource params = new BeanPropertySqlParameterSource(entity);
        namedParameterJdbcTemplate.update(sql.toString(), params);
    }
    
    public int updateRFIDData(AdjustStockModel data) {
    	StringBuilder sql = new StringBuilder();
		sql.append("UPDATE rfid_tag SET ");
        sql.append("finished_flg = :finished_flg,");
        sql.append("user_id = :user_id, ");
        sql.append("program_id = :program_id, ");
        sql.append("modified_datetime = now() ");
        sql.append("WHERE rcv_link_no = :rcv_link_no ");
        return namedParameterJdbcTemplate.update(sql.toString(), new BeanPropertySqlParameterSource(data));
    }
    
    public int updateReceivingData(AdjustStockModel data, boolean receiveMenu) {
    	StringBuilder sql = new StringBuilder();		
		sql.append("UPDATE receiving_data SET ");
		sql.append("rcv_result_qtty = :rcv_result_qtty, ");
		sql.append("rcv_remain_qtty = :rcv_remain_qtty, ");
		if(receiveMenu) sql.append("deleted_flg = 1, "); // For receiving menu
		sql.append("user_id = :user_id, ");
		sql.append("program_id = :program_id, ");
		sql.append("modified_datetime = now() ");
		sql.append("WHERE rcv_link_no = :rcv_link_no AND deleted_flg = 0;");
        return namedParameterJdbcTemplate.update(sql.toString(), new BeanPropertySqlParameterSource(data));
    }
    
    public ReceivingModel selectRcvRFIDData(String rcv_link_no){
    	StringBuilder sql = selectDataReceivingSql().append("AND rcv.rcv_link_no = ? \n");
        if(jdbcTemplate.queryForObject(MySqlUtil.rowCountSql(sql), Integer.class, rcv_link_no) > 0){
            return jdbcTemplate.queryForObject(sql.toString(), new BeanPropertyRowMapper<>(ReceivingModel.class), rcv_link_no);
        }else {
        	return new ReceivingModel();
        }
    }
    
    public int updateRFIDReceiving(ReceivingModel data) {
        StringBuilder sql = new StringBuilder();		
        sql.append("UPDATE receiving_data SET ");
        sql.append("rfid_no = NULL, ");
		sql.append("user_id = :user_id, ");
		sql.append("program_id = :program_id, ");
		sql.append("modified_datetime = now() ");
		sql.append("WHERE rcv_link_no = :rcv_link_no AND deleted_flg = 0;");
        return namedParameterJdbcTemplate.update(sql.toString(), new BeanPropertySqlParameterSource(data));
    }
    
    public int updateRcvLinkNoRFID(ReceivingModel data) {
        StringBuilder sql = new StringBuilder();		
        sql.append("UPDATE rfid_tag SET ");
        sql.append("rcv_link_no = NULL, ");
        sql.append("user_id = :user_id, ");
        sql.append("program_id = :program_id, ");
        sql.append("modified_datetime = now() ");
        sql.append("WHERE rfid_no = :rfid_no AND finished_flg = 0;");
        return namedParameterJdbcTemplate.update(sql.toString(), new BeanPropertySqlParameterSource(data));
    }
}