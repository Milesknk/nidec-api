package th.co.pentasol.pcs.purchase.daoimpl;

import javax.sql.DataSource;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Component;

import th.co.pentasol.pcs.purchase.entity.PurchasePriceEntity;

@Component
public class PurchasePriceDaoImpl{
	NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    JdbcTemplate jdbcTemplate;

    public PurchasePriceDaoImpl(DataSource dataSource) {
    	this.jdbcTemplate = new JdbcTemplate(dataSource);
    	this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
    }
    
    public PurchasePriceEntity findBySupplierAndItemAndDate(String supplierCode, String itemCode, Integer date) {
    	String sql = "SELECT price.*, item.item_nm1, supp.place_nm as supplier_nm FROM m_purchase_prices as price " + 
                     "INNER JOIN m_items  as item ON item.item_cust_cd = price.item_cust_cd AND item.item_cd = price.item_cd AND item.item_rev_no = price.item_rev_no AND item.deleted_flg = 0 " + 
                     "INNER JOIN m_places as supp ON supp.place_cd     = price.supplier_cd  AND supp.outside_flg = 1 AND supp.effect_date <= :date AND :date <= supp.exp_date AND supp.deleted_flg = 0 " +
                     "WHERE price.deleted_flg = 0 AND price.supplier_cd = :supplier_cd AND price.pur_item_cd = :pur_item_cd " + 
                     "AND :date >= price.effect_date AND :date <= price.exp_date " + 
                     "ORDER BY price.effect_date ASC LIMIT 1";
    	try {
    		SqlParameterSource params = new MapSqlParameterSource()
    				.addValue("supplier_cd", supplierCode)
    				.addValue("pur_item_cd", itemCode)
    				.addValue("date", date);
    		return namedParameterJdbcTemplate.queryForObject(sql, params, new BeanPropertyRowMapper<>(PurchasePriceEntity.class));
    	}catch (EmptyResultDataAccessException ignored) {
    		return null;
    	}
    }
}
