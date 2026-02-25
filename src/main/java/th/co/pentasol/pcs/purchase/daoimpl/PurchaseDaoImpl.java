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
import org.springframework.stereotype.Component;
import th.co.pentasol.pcs.purchase.entity.AdjustStockEntity;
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

    public PurchaseFilterModel getFilter(PurchaseFilterModel filter){
    	///For rcv
        if(Util.isNotEmpty(filter.getRcv_no())) filter.setRcv_no(SqlUtil.valueLike(filter.getRcv_no()));
        if(Util.isNotEmpty(filter.getRcv_link_no())) filter.setRcv_link_no(SqlUtil.valueLike(filter.getRcv_link_no()));
        if(Util.isNotEmpty(filter.getRcv_run_id())) filter.setRcv_run_id(SqlUtil.valueLike(filter.getRcv_run_id()));
        if(Util.isNotEmpty(filter.getRcv_cavno())) filter.setRcv_cavno(SqlUtil.valueLike(filter.getRcv_cavno()));
        if(Util.isNotEmpty(filter.getPart_code())) filter.setPart_code(SqlUtil.valueLike(filter.getPart_code()));
        if(Util.isNotEmpty(filter.getRcv_runing())) filter.setRcv_runing(SqlUtil.valueLike(filter.getRcv_runing()));
        if(Util.isNotEmpty(filter.getGroup_code())) filter.setGroup_code(SqlUtil.valueLike(filter.getGroup_code()));
        if(Util.isNotEmpty(filter.getVd_code())) filter.setVd_code(SqlUtil.valueLike(filter.getVd_code()));
        if(Util.isNotEmpty(filter.getVd_name())) filter.setVd_name(SqlUtil.valueLike(filter.getVd_name()));
        
        //For kitting
        if(Util.isNotEmpty(filter.getKitting_no())) filter.setKitting_no(SqlUtil.valueLike(filter.getKitting_no()));
        if(Util.isNotEmpty(filter.getRfid_no())) filter.setRfid_no(SqlUtil.valueLike(filter.getRfid_no()));
        if(Util.isNotEmpty(filter.getRfid_box())) filter.setRfid_box(SqlUtil.valueLike(filter.getRfid_box()));
        if(Util.isNotEmpty(filter.getPart_group())) filter.setPart_group(SqlUtil.valueLike(filter.getPart_group()));
        if(Util.isNotEmpty(filter.getModel())) filter.setModel(SqlUtil.valueLike(filter.getModel()));
        
        //For export (Ex. yyyy-mm-dd -> yyyymmdd) Remark : Do not change name of filter below (NIDEC use) 
    	if(!Objects.isNull(filter.getFrom_date())) filter.setFrom_date(DateTimeUtil.convertDateToyyyyMMdd(DateTimeUtil.convertStringToDateYYYYMMDD(filter.getFrom_date())));
    	if(!Objects.isNull(filter.getTo_date())) filter.setTo_date(DateTimeUtil.convertDateToyyyyMMdd(DateTimeUtil.convertStringToDateYYYYMMDD(filter.getTo_date())));
    	if(!Objects.isNull(filter.getBox_from_date())) filter.setBox_from_date(DateTimeUtil.convertDateToyyyyMMdd(DateTimeUtil.convertStringToDateYYYYMMDD(filter.getBox_from_date())));
    	if(!Objects.isNull(filter.getBox_to_date())) filter.setBox_to_date(DateTimeUtil.convertDateToyyyyMMdd(DateTimeUtil.convertStringToDateYYYYMMDD(filter.getBox_to_date())));
    	if(!Objects.isNull(filter.getIssued_date_from())) filter.setIssued_date_from(DateTimeUtil.convertDateToyyyyMMdd(DateTimeUtil.convertStringToDateYYYYMMDD(filter.getIssued_date_from())));
    	if(!Objects.isNull(filter.getIssued_date_to())) filter.setIssued_date_to(DateTimeUtil.convertDateToyyyyMMdd(DateTimeUtil.convertStringToDateYYYYMMDD(filter.getIssued_date_to())));
        
        //For stock
        if(Util.isNotEmpty(filter.getLot_no())) filter.setLot_no(SqlUtil.valueLike(filter.getLot_no()));
        
        //For all
        if(Util.isNotEmpty(filter.getModifiedBy())) filter.setModifiedBy(SqlUtil.valueLike(filter.getModifiedBy()));
        return filter;
    }
    
    private StringBuilder selectListReceivingSql(boolean count, PurchaseFilterModel filter){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT rcv.*, IFNULL(usr.user_fname, rcv.user_id) AS modifiedBy, IFNULL(rcv.modified_datetime, rcv.created_datetime) AS modifiedDate \n");
        sql.append("FROM receiving_data AS rcv \n");
        sql.append("LEFT OUTER JOIN m_user AS usr ON usr.user_name = rcv.user_id AND usr.deleted_flg = 0 \n");
        sql.append("WHERE rcv.deleted_flg = 0 ");
        if(!Objects.isNull(filter)){
            if(Util.isNotEmpty(filter.getRcv_no())) sql.append("AND rcv.rcv_no LIKE :rcv_no ");
            if(Util.isNotEmpty(filter.getRfid_no())) sql.append("AND rcv.rfid_no LIKE :rfid_no ");
            if(Util.isNotEmpty(filter.getPart_code())) sql.append("AND rcv.part_code LIKE :part_code ");
            if(Util.isNotEmpty(filter.getRcv_run_id())) sql.append("AND rcv.rcv_run_id LIKE :rcv_run_id ");
            if(Util.isNotEmpty(filter.getRcv_link_no())) sql.append("AND rcv.rcv_link_no LIKE :rcv_link_no ");
            if(Util.isNotEmpty(filter.getRcv_cavno())) sql.append("AND rcv.rcv_cavno LIKE :rcv_cavno ");
            if(Util.isNotEmpty(filter.getRcv_runing())) sql.append("AND rcv.rcv_runing LIKE :rcv_runing ");
            if(Util.isNotEmpty(filter.getGroup_code())) sql.append("AND rcv.group_code LIKE :group_code ");
            if(Util.isNotEmpty(filter.getVd_code())) sql.append("AND rcv.rcv_vd_code LIKE :vd_code ");
            if(Util.isNotEmpty(filter.getVd_name())) sql.append("AND rcv.vd_name LIKE :vd_name ");
            if(Util.isNotEmpty(filter.getPlace_code())) sql.append("AND rcv.place_code = :place_code ");
            if(Util.isNotEmpty(filter.getModifiedBy())) sql.append("AND IFNULL(usr.user_fname, rcv.user_id) LIKE :modifiedBy ");
            if(filter.getRcv_date() != null) sql.append("AND DATE_FORMAT(rcv.rcv_date,'%Y-%m-%d') = DATE_FORMAT(:rcv_date,'%Y-%m-%d') ");
            if(filter.getRcv_time() != null) sql.append("AND TIME(rcv.rcv_time) = TIME(:rcv_time) ");
            if(filter.getModifiedDate() != null) sql.append("AND DATE_FORMAT(rcv.modified_datetime,'%Y-%m-%d') = DATE_FORMAT(:modifiedDate,'%Y-%m-%d') ");
            
            if(Util.isNotEmpty(filter.getFrom_date())) sql.append("AND DATE_FORMAT(SUBSTR(rcv.rcv_date,1,10),'%Y-%m-%d') >= DATE_FORMAT(:from_date,'%Y-%m-%d') ");
            if(Util.isNotEmpty(filter.getTo_date())) sql.append("AND DATE_FORMAT(SUBSTR(rcv.rcv_date,1,10),'%Y-%m-%d') <= DATE_FORMAT(:to_date,'%Y-%m-%d') ");
            if(Util.isNotEmpty(filter.getFrom_time())) sql.append("AND TIME(rcv_time) >= TIME(:from_time) ");
            if(Util.isNotEmpty(filter.getTo_time())) sql.append("AND TIME(rcv_time) <= TIME(:to_time)");
            if(!count) {
            	if(filter.getSortBy().equals("")) {
            		filter.setSortBy("modifiedDatetime");	
            		filter.setAscOrder(false);
            	}
            	sql.append(SqlUtil.limit(getReceivingColumnOrderBy(filter), filter.getPageNo(), filter.getPageSize()));
            }
        }
        return sql;
    }
    
    private String getReceivingColumnOrderBy(PurchaseFilterModel filter){
        Map<String, String> columns = Map.of(
                "rcv_no", "rcv.rcv_no",
                "rcv_link_no", "rcv.rcv_link_no",
                "rfid_no", "rcv.rfid_no",
                "rcv_part_code", "rcv.part_code",
                "rcv_date","rcv.rcv_date",
                "rcv_time","rcv.rcv_time",
                "place_code", "rcv.place_code",
                "rcv_vd_code", "rcv.rcv_vd_code",
                "modifiedBy", "usr.user_fname",
                "modifiedDatetime", "IFNULL(rcv.modified_datetime, rcv.created_datetime)"
        );
        return columns.get(filter.getSortBy()) + " " + (filter.isAscOrder() ? ConstantsUtil.ORDERING.ASC : ConstantsUtil.ORDERING.DESC);
    }
    
    public Long countByFilter(PurchaseFilterModel filter){
    	filter = getFilter(filter);
        return namedParameterJdbcTemplate.queryForObject(SqlUtil.rowCountSql(selectListReceivingSql(true, filter)),
                new BeanPropertySqlParameterSource(filter),
                Long.class);
    }
    
    public List<ReceivingModel> findAllByFilter(PurchaseFilterModel filter){
        try {
            return namedParameterJdbcTemplate.query(selectListReceivingSql(false, filter).toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(ReceivingModel.class));
        }catch (EmptyResultDataAccessException ignored){
            return new ArrayList<>();
        }
    }
    
    private StringBuilder selectListKittingSql(boolean count, PurchaseFilterModel filter){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT ktg.kitting_no, IFNULL(ktg.rfid_no,(SELECT GROUP_CONCAT(rfid_no) FROM kitting_data WHERE kitting_no = ktg.kitting_no \n"); 
        sql.append("AND part_code = ktg.part_code AND rev_no > 0)) AS rfid_no, ktg.rfid_box, ktg.part_code, ktg.material_slip, ktg.model, \n");
        sql.append("ktg.storage_location_sap, ktg.qty_requested, ktg.part_group, ktg.created_at, IFNULL(usr.user_fname, ktg.user_id) AS modifiedBy, \n");
        sql.append("DATE_FORMAT(ktg.created_at,'%Y-%m-%d') AS createdDate, DATE_FORMAT(ktg.created_at,'%Y-%m-%d HH:mm:ss') AS createdTime \n");
        sql.append("FROM kitting_data as ktg \n"); 
        sql.append("LEFT OUTER JOIN m_user AS usr ON usr.user_name = ktg.user_id AND usr.deleted_flg = 0 \n");
        sql.append("WHERE ktg.deleted_flg = 0 AND ktg.rev_no = 0\n");
        if(!Objects.isNull(filter)){
            if(Util.isNotEmpty(filter.getKitting_no())) sql.append("AND ktg.kitting_no LIKE :kitting_no \n");
            if(Util.isNotEmpty(filter.getRfid_no())) sql.append("AND ktg.rfid_no LIKE :rfid_no \n");
            if(Util.isNotEmpty(filter.getRfid_box())) sql.append("AND ktg.rfid_box LIKE :rfid_box \n");
            if(Util.isNotEmpty(filter.getPart_code())) sql.append("AND ktg.part_code LIKE :part_code \n");
            if(Util.isNotEmpty(filter.getPart_group())) sql.append("AND ktg.part_group LIKE :part_group \n");
            if(Util.isNotEmpty(filter.getPart_group())) sql.append("AND ktg.model LIKE :model \n");
            if(Util.isNotEmpty(filter.getFrom_date())) sql.append("AND DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y-%m-%d') >= DATE_FORMAT(:from_date,'%Y-%m-%d') \n");
            if(Util.isNotEmpty(filter.getTo_date())) sql.append("AND DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y-%m-%d') <= DATE_FORMAT(:to_date,'%Y-%m-%d') \n");
            if(Util.isNotEmpty(filter.getFrom_time())) sql.append("AND TIME(SUBSTR(ktg.created_at,12,8)) >= TIME(:from_time) \n");
            if(Util.isNotEmpty(filter.getTo_time())) sql.append("AND TIME(SUBSTR(ktg.created_at,12,8)) <= TIME(:to_time) \n");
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
    
    public Long countKittingByFilter(PurchaseFilterModel filter){
    	filter = getFilter(filter);
        return namedParameterJdbcTemplate.queryForObject(SqlUtil.rowCountSql(selectListKittingSql(true, filter)),
                new BeanPropertySqlParameterSource(filter),
                Long.class);
    }
    
    public List<KittingModel> findAllKittingByFilter(PurchaseFilterModel filter){
        try {
            return namedParameterJdbcTemplate.query(selectListKittingSql(false, filter).toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(KittingModel.class));
        }catch (EmptyResultDataAccessException ignored){
            return new ArrayList<>();
        }
    }
    
    private StringBuilder selectListExportSql(boolean count, PurchaseFilterModel filter){
    	boolean hasfilter = false;
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT ktg.kitting_no, 0 AS rev_no, ktg.id, ktg.item_no, ktg.part_code, item.item_nm1 AS part_name, \n"); 
        sql.append("ktg.material_slip, ktg.qty, ktg.user_id, ktg.created_at, ktg.remarks, ktg.model, ktg.part_group, \n"); 
        sql.append("ktg.types,ktg.pd_receive, item.item_group_3_div AS dwg_no,item.item_group_2_div AS product, \n"); 
        sql.append("ktg_0.qty_requested AS qty_requested, \n"); 
        sql.append("IFNULL((SELECT GROUP_CONCAT(t.rcv_link_no) FROM kitting_data AS k \n");
        sql.append("INNER JOIN rfid_tag AS t ON t.rfid_no = k.rfid_no AND t.deleted_flg = 0 \n");  
        sql.append("WHERE k.deleted_flg = 0 AND k.kitting_no = ktg.kitting_no AND k.item_no = ktg.item_no \n"); 
        sql.append("AND k.id = ktg.id AND k.part_code = ktg.part_code AND k.rev_no > 0  \n");
        sql.append("GROUP BY k.kitting_no,k.part_code,k.item_no,k.id),rfid.rcv_link_no) AS issued_from_tag, \n"); 
        sql.append("IFNULL(rcv.group_code, rcv_1.group_code) AS group_code, \n"); 
        sql.append("IFNULL(rcv.rcv_inv, rcv_1.rcv_inv) AS rcv_inv, \n"); 
        sql.append("IFNULL(rcv.vd_name, rcv_1.vd_name) AS vd_name, \n"); 
        sql.append("IFNULL(IFNULL(rcv.received_flg, rcv_1.received_flg),0) AS received_flg, \n"); 
        sql.append("IFNULL(res.user_id, res_1.user_id) AS received_user, \n"); 
        sql.append("IFNULL(res.p_result_date, res_1.p_result_date) AS received_date, \n"); 
        sql.append("IFNULL(res.p_result_time_act, res_1.p_result_time_act) AS received_time, \n"); 
        sql.append("ktg.issued_flg, move.user_id AS issued_user, move.issued_date, move.issued_time, \n"); 
        sql.append("IFNULL(box_h.box_flg,0) AS wh_flg, box_h.wh_user, box_h.box_date AS wh_date, box_h.box_time AS wh_time, \n"); 
        sql.append("ng_wh.reason AS wh_remark, \n"); 
        sql.append("IFNULL(box_h.received_flg,0) AS pd_flg, box_h.pd_user, box_h.received_date AS pd_date, box_h.received_time AS pd_time, \n"); 
        sql.append("ng_pd.reason AS pd_remark \n");
        sql.append("FROM kitting_data AS ktg \n");  
        sql.append("INNER JOIN m_items AS item ON item.item_cd = ktg.part_code \n"); 
        sql.append("INNER JOIN rfid_tag AS rfid ON rfid.rfid_no = ktg.rfid_no \n"); 
        sql.append("INNER JOIN receiving_data AS rcv ON rcv.rcv_link_no = rfid.rcv_link_no \n"); 
        sql.append("AND rcv.rfid_no = rfid.rfid_no AND rcv.received_flg = 1 AND rcv.deleted_flg = 0 \n");  
        if(Util.isNotEmpty(filter.getRcv_link_no())) {
        	sql.append("AND rcv.rcv_link_no LIKE :rcv_link_no ");
	 		hasfilter = true;
        }
        sql.append("INNER JOIN pur_result AS res ON res.p_order_no = rcv.p_order_no AND res.item_cd = rcv.part_code \n");
        sql.append("INNER JOIN st_move AS move ON move.item_cd = ktg.part_code AND move.src_lot_no = res.p_result_lot_no \n");
        sql.append("AND move.lot_no = ktg.id AND move.place_cd = rcv.locate_name \n"); 
        if(!Util.isNullValue(filter.getIssued_date_from())) {
        	sql.append("AND move.issued_date >= " + filter.getIssued_date_from() + " \n");
	 		hasfilter = true;
        }
        if(!Util.isNullValue(filter.getIssued_date_to())) {
        	sql.append("AND move.issued_date <= " + filter.getIssued_date_to() + " \n");
	 		hasfilter = true;
        }
        sql.append("LEFT OUTER JOIN rfid_box_detail AS box_d ON box_d.rfid_no = ktg.rfid_box AND box_d.kitting_no = ktg.kitting_no \n");
        sql.append("AND box_d.part_code = ktg.part_code AND box_d.item_no = ktg.item_no \n");
        sql.append("LEFT OUTER JOIN rfid_box_header AS box_h ON box_h.rfid_no = box_d.rfid_no AND box_h.box_flg = 1 \n");
        sql.append("LEFT OUTER JOIN move_ng AS ng_wh ON ng_wh.kitting_no = ktg.kitting_no \n"); 
        sql.append("AND ng_wh.part_code = ktg.part_code AND ng_wh.lot_no = ktg.id AND ng_wh.rfid_no = ktg.rfid_box \n"); 
        sql.append("AND ng_wh.item_no = ktg.item_no AND ng_wh.menu = 'W/H Sending' \n");
        sql.append("LEFT OUTER JOIN move_ng AS ng_pd ON ng_pd.kitting_no = ktg.kitting_no \n"); 
        sql.append("AND ng_pd.part_code = ktg.part_code AND ng_pd.lot_no = ktg.id AND ng_pd.rfid_no = ktg.rfid_box \n"); 
        sql.append("AND ng_pd.item_no = ktg.item_no AND ng_pd.menu = 'PD Receiving' \n");
        sql.append("LEFT OUTER JOIN kitting_data AS ktg_0 ON ktg_0.kitting_no = ktg.kitting_no AND ktg_0.item_no = ktg.item_no \n"); 
        sql.append("AND ktg_0.id = ktg.id AND ktg_0.part_code = ktg.part_code AND ktg_0.rev_no = 0 \n");
        sql.append("LEFT OUTER JOIN kitting_data AS ktg_1 ON ktg_1.kitting_no = ktg.kitting_no AND ktg_1.item_no = ktg.item_no \n"); 
        sql.append("AND ktg_1.id = ktg.id AND ktg_1.part_code = ktg.part_code AND ktg_1.rev_no = 1 \n");
        sql.append("LEFT OUTER JOIN rfid_tag AS rfid_1 ON rfid_1.rfid_no = ktg_1.rfid_no \n"); 
        sql.append("LEFT OUTER JOIN receiving_data AS rcv_1 ON rcv_1.rfid_no = rfid_1.rfid_no AND rcv_1.rcv_link_no = rfid_1.rcv_link_no \n"); 
        sql.append("AND rcv_1.received_flg = 1 AND rcv_1.deleted_flg = 0 \n");  
        sql.append("LEFT OUTER JOIN pur_result AS res_1 ON res_1.p_order_no = rcv_1.p_order_no AND res_1.item_cd = rcv_1.part_code \n");
        sql.append("WHERE ktg.issued_flg = 1 \n");
	 	if(!Util.isNullValue(filter.getBox_from_date())) {
	 		sql.append("AND box_h.box_date >= " + filter.getBox_from_date() + " \n");
	 		hasfilter = true;
	 	}
	 	if(!Util.isNullValue(filter.getBox_to_date())) {
	 		sql.append("AND box_h.box_date <= " + filter.getBox_to_date() + " \n");
	 		hasfilter = true;
	 	}
        if(Util.isNotEmpty(filter.getKitting_no())) {
        	sql.append("AND ktg.kitting_no LIKE :kitting_no ");
        	filter.setSortBy("item_no");
	 		hasfilter = true;
        } 
        if(!Util.isNullValue(filter.getFrom_date()) || !Util.isNullValue(filter.getTo_date())) { 
        	if(!Util.isNullValue(filter.getFrom_date())) sql.append("AND ktg.created_at >= '" + DateTimeUtil.convertDateToyyyymmdd(DateTimeUtil.convertStringToDate(filter.getFrom_date())) + " 00:00:00' \n" );
        	if(!Util.isNullValue(filter.getTo_date())) sql.append("AND ktg.created_at <= '" + DateTimeUtil.convertDateToyyyymmdd(DateTimeUtil.convertStringToDate(filter.getTo_date())) + " 23:59:59' \n");
    		hasfilter = true;
        }
        if(!hasfilter) {
            sql.append("AND ktg.created_at >= '" + DateTimeUtil.convertDateToyyyymmdd(new Date()) + " 00:00:00' \n" );
            sql.append("AND ktg.created_at <= '" + DateTimeUtil.convertDateToyyyymmdd(new Date()) + " 23:59:59' \n");
        }
        sql.append("GROUP BY ktg.kitting_no, ktg.part_code, ktg.item_no, ktg.id \n");
        if(filter.isWhSent()) sql.append("AND IFNULL(box_h.box_flg,0) = 1 ");
        if(filter.isPdReceived()) sql.append("AND IFNULL(box_h.received_flg,0) = 1 ");
        if(!count) {
        	if(!Util.isNullValue(filter.getSortBy())) {
        		if(filter.getSortBy().equals("")) {
        			filter.setSortBy("default");
            		filter.setAscOrder(true);
            	}
            	sql.append(SqlUtil.limit(getExportColumnOrderBy(filter), filter.getPageNo(), filter.getPageSize()));
        	}
        }
        return sql;
    }
    
    private String getExportColumnOrderBy(PurchaseFilterModel filter){
        Map<String, String> columns = Map.of(
        		"default", "ktg.kitting_no, ktg.item_no",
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
    
    public Long countExportByFilter(PurchaseFilterModel filter){
    	filter = getFilter(filter);
        return namedParameterJdbcTemplate.queryForObject(SqlUtil.rowCountSql(selectListExportSql(true, filter)),
                new BeanPropertySqlParameterSource(filter),
                Long.class);
    }
    
    public List<KittingModel> findAllExportByFilter(PurchaseFilterModel filter){
        try {
            return namedParameterJdbcTemplate.query(selectListExportSql(false, filter).toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(KittingModel.class));
        }catch (EmptyResultDataAccessException ignored){
            return new ArrayList<>();
        }
    }
    
    public String sqlPicking(PurchaseFilterModel filter){
    	StringBuilder sql = new StringBuilder();
    	System.out.println("==============================REPORT SQL==============================");
    	sql.append("SELECT report.part_code, report.part_name, report.batch, report.kitting_no, \n");  
    	sql.append("report.rcv_link_no, report.material_slip, report.rcv_inv, report.rcv_pono, \n");  
    	sql.append("report.rcv_vd_code, report.qty_requested, report.inout_date_act, \n");  
    	sql.append("report.model, report.remark, report.inout_time_act, \n");  
    	sql.append("IF(report.movement_type = report.storage_location_sap,'MT30', \n");  
    	sql.append("IF(report.movement_type = 'M011','MT40', \n");  
    	sql.append("IF(report.movement_type = 'D002','MT50','MT20'))) AS movement_type, \n");  
    	sql.append("report.created_date, report.created_time, locate_from, locate_to \n");  
    	sql.append("FROM ( \n"); 
    	sql.append("SELECT ktg.part_code, ktg.part_name, ('X') AS  batch, ktg.kitting_no, \n");  
    	sql.append("(SELECT GROUP_CONCAT(rcv_link_no) FROM receiving_data AS r \n"); 
    	sql.append("LEFT OUTER JOIN kitting_data AS k ON k.rfid_no = r.rfid_no AND k.part_code = r.part_code \n"); 
    	sql.append("WHERE k.kitting_no = ktg.kitting_no AND k.part_code = ktg.part_code) AS rcv_link_no, ktg.id, \n");  
    	sql.append("in_out.inout_date_act, in_out.inout_time_act, \n");  
    	sql.append("ktg.model, box.remark, DATE_FORMAT(SUBSTR(ktg.created_at,1,10),'%Y/%m/%d') AS created_date, \n");  
    	sql.append("SUBSTR(ktg.created_at,12,10) AS created_time, IFNULL(rcv.rcv_inv,rcv_1.rcv_inv) AS rcv_inv, \n"); 
    	sql.append("IFNULL(IFNULL(rcv.rcv_pono,''),IFNULL(rcv_1.rcv_pono,'')) AS rcv_pono, IFNULL(rcv.rcv_vd_code,rcv_1.rcv_vd_code) AS rcv_vd_code, \n");  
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
    	sql.append("LEFT OUTER JOIN receiving_data AS rcv ON rcv.rcv_link_no = rfid.rcv_link_no AND rcv.rfid_no = ktg.rfid_no \n");  
    	sql.append("AND ktg.part_code = rcv.part_code AND rcv.deleted_flg = 0 AND rcv.received_flg = 1 \n");  
    	sql.append("LEFT OUTER JOIN kitting_data AS ktg_1 ON ktg_1.kitting_no = ktg.kitting_no AND ktg_1.id = ktg.id \n"); 
    	sql.append("AND ktg_1.item_no = ktg.item_no AND ktg_1.part_code = ktg.part_code \n");  
    	sql.append("AND ktg_1.deleted_flg = 0 AND ktg_1.issued_flg = 1  AND ktg_1.rev_no = 1 \n"); 
    	sql.append("LEFT OUTER JOIN receiving_data AS rcv_1 ON rcv_1.rfid_no = ktg_1.rfid_no AND rcv_1.part_code = ktg_1.part_code \n");  
    	sql.append("AND rcv_1.deleted_flg = 0 AND rcv_1.received_flg = 1 \n");  
    	sql.append("LEFT OUTER JOIN st_lot_inout AS in_out ON in_out.item_cd = ktg.part_code AND in_out.ITEM_CUST_CD = '' \n");  
    	sql.append("AND in_out.ITEM_REV_NO = 0 AND LOT_NO = ktg.id AND INOUT_DIV = 51 AND in_out.PLACE_CD = ktg.storage_location_sap \n");  
    	sql.append("WHERE ktg.rev_no = 0 AND ktg.issued_flg = 1 \n");  
		if(!Util.isNullValue(filter.getFrom_time()) && !Util.isNullValue(filter.getTo_time())) { // For auto export auto sap
			if(!Util.isNullValue(filter.getFrom_date())) sql.append("AND in_out.inout_date_act >= " + filter.getFrom_date() + " \n"); 
	    	if(!Util.isNullValue(filter.getTo_date())) sql.append("AND in_out.inout_date_act <= " + filter.getTo_date() + " \n"); 
			if(filter.getFrom_date().equals(filter.getTo_date())) { // Same date can use time without condition check
				sql.append("AND in_out.inout_time_act >= " + filter.getFrom_time() + " \n");
				sql.append("AND in_out.inout_time_act <= " + filter.getTo_time() + " \n");
			}else { // Check date and use condition start time with start date and end time with end date
				sql.append("AND IF(in_out.inout_date_act = " + filter.getFrom_date() + ",\n");
				sql.append("in_out.inout_time_act >= " + filter.getFrom_time() + ",");
				sql.append("in_out.inout_time_act <= " + filter.getTo_time() + ") \n");
			}
		}else { // For manual export
        	if(!Util.isNullValue(filter.getFrom_date())) sql.append("AND ktg.created_at >= '" + DateTimeUtil.convertDateToyyyymmdd(DateTimeUtil.convertStringToDate(filter.getFrom_date())) + " 00:00:00' \n" );
        	if(!Util.isNullValue(filter.getTo_date())) sql.append("AND ktg.created_at <= '" + DateTimeUtil.convertDateToyyyymmdd(DateTimeUtil.convertStringToDate(filter.getTo_date())) + " 23:59:59' \n");
			if(!Util.isNullValue(filter.getIssued_date_from())) sql.append("AND in_out.inout_date_act >= " + filter.getIssued_date_from() + " \n");
	    	if(!Util.isNullValue(filter.getIssued_date_to())) sql.append("AND in_out.inout_date_act <= " + filter.getIssued_date_to() + " \n");
	    	if(!Util.isNullValue(filter.getBox_from_date())) sql.append("AND box.box_date >= " + filter.getBox_from_date() + " \n");
    	 	if(!Util.isNullValue(filter.getBox_to_date())) sql.append("AND box.box_date <= " + filter.getBox_to_date() + " \n");
		}
		sql.append("GROUP BY ktg.kitting_no,ktg.part_code,ktg.item_no,ktg.rev_no \n");
		sql.append("ORDER BY ktg.created_at ASC \n");
		sql.append(") AS report \n");
        System.out.println(sql);
        System.out.println("======================================================================");
    	return sql.toString();
    }
    
    public boolean checkExportPicking(PurchaseFilterModel filter){
    	filter = getFilter(filter);
    	String sql = sqlPicking(filter);
    	try {
    		return jdbcTemplate.queryForObject(MySqlUtil.rowCountSql(sql), Integer.class) > 0;
    	}catch (EmptyResultDataAccessException ignored){
    		return false;
    	}
    }
    
    private StringBuilder selectStockSql(boolean count, PurchaseFilterModel filter){
    	StringBuilder sql = new StringBuilder("\n");
    	if(filter.getGroupBy().equals("rcv_link_no")) {
    		sql.append("SELECT rcv.rcv_link_no, rcv.rcv_link_rev_no, rcv.rcv_no, rcv.rcv_plan_qtty, rcv.rcv_result_qtty, rcv.part_code AS itemCode , 0 AS itemRevNo, '' AS itemCustCd, \n");
            sql.append("res.proc_cd AS procCode, res.p_result_lot_no AS lotNo, rcv.place_code AS placeCode, rcv.rcv_remain_qtty AS goodStockQtty,rcv.rfid_no \n");
            sql.append("FROM receiving_data AS rcv \n");
            sql.append("INNER JOIN pur_result AS res ON res.p_order_no = rcv.p_order_no \n");
            sql.append("WHERE rcv.deleted_flg = 0 AND rcv.received_flg = 1 AND res.p_order_no IS NOT NULL \n");
            if(!Objects.isNull(filter)){
                if(Util.isNotEmpty(filter.getRcv_no())) sql.append("AND rcv.rcv_no LIKE :rcv_no ");
                if(Util.isNotEmpty(filter.getRcv_link_no())) sql.append("AND rcv.rcv_link_no LIKE :rcv_link_no ");
                if(Util.isNotEmpty(filter.getPart_code())) sql.append("AND rcv.part_code LIKE :part_code ");
                if(Util.isNotEmpty(filter.getPlace_code())) sql.append("AND rcv.place_code = :place_code ");
                if(Util.isNotEmpty(filter.getLot_no())) sql.append("AND res.p_result_lot_no LIKE :lot_no ");
                if(filter.isHaveStock()) sql.append("AND rcv.rcv_remain_qtty > 0 ");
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
            sql.append("WHERE lot.stock_yyyymm = '999999' AND lot.work_place_cd NOT IN ('R011','M011','L011') \n");
            sql.append("AND lot.work_place_cd IN (SELECT place_cd FROM m_places WHERE deleted_flg = 0) \n");
    		if(!Objects.isNull(filter)){
                if(Util.isNotEmpty(filter.getPart_code())) sql.append("AND lot.item_cd LIKE :part_code ");
                if(Util.isNotEmpty(filter.getLot_no())) sql.append("AND lot.lot_no LIKE :lot_no ");
                if(Util.isNotEmpty(filter.getPlace_code())) sql.append("AND lot.work_place_cd = :place_code ");
                if(filter.isHaveStock()) sql.append("AND lot.good_stock_qtty > 0 ");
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
    
    private String getStockColumnOrderBy(PurchaseFilterModel filter){
        Map<String, String> columns = Map.of(
                "rcv_no", "rcv.rcv_no",
                "rcv_link_no", "rcv.rcv_link_no",
                "itemCode", (filter.getGroupBy().equals("rcv_link_no") ? "rcv.part_code" : "lot.item_cd") ,
                "lotNo", (filter.getGroupBy().equals("rcv_link_no") ? "res.p_result_lot_no" : "lot.lot_no") ,
                "placeCode", (filter.getGroupBy().equals("rcv_link_no") ? "rcv.place_code" : "lot.work_place_cd") ,
                "modified_datetime", "IFNULL(rcv.modified_datetime, rcv.created_datetime)",
                "item_cd", "lot.item_cd"
        );
        return columns.get(filter.getSortBy()) + " " + (filter.isAscOrder() ? ConstantsUtil.ORDERING.ASC : ConstantsUtil.ORDERING.DESC);
    }
    
    public Long countStockByFilter(PurchaseFilterModel filter){
    	filter = getFilter(filter);
        return namedParameterJdbcTemplate.queryForObject(SqlUtil.rowCountSql(selectStockSql(true, filter)),
                new BeanPropertySqlParameterSource(filter),
                Long.class);
    }
    
    public List<AdjustStockEntity> findAllStockByFilter(PurchaseFilterModel filter){
        try {
            return namedParameterJdbcTemplate.query(selectStockSql(false, filter).toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(AdjustStockEntity.class));
        }catch (EmptyResultDataAccessException ignored){
            return new ArrayList<>();
        }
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