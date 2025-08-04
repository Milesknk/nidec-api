package th.co.pentasol.pcs.purchase.daoimpl;

import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import th.co.pentasol.pcs.purchase.entity.ItemEntity;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import th.co.pentasol.pcs.purchase.model.filter.AutocompleteFilter;
import th.co.pentasol.pcs.purchase.util.Util;

import java.util.Date;
import java.util.List;

import javax.sql.DataSource;

@Component
public class ItemDaoImpl{
    JdbcTemplate jdbcTemplate;
    NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public ItemDaoImpl(DataSource dataSource) {
    	this.jdbcTemplate = new JdbcTemplate(dataSource);
    	this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
    }

    private StringBuilder select(){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT item.*, procs.proc_div, procs.proc_cd, places.work_place_cd FROM m_items as item \n");
        sql.append("INNER JOIN m_item_procs  as procs  ON procs.item_cust_cd  = item.item_cust_cd AND procs.item_cd  = item.item_cd AND procs.item_rev_no  = item.item_rev_no AND procs.line_no  = 1 AND procs.deleted_flg = 0 \n");
        sql.append("INNER JOIN m_item_places as places ON places.item_cust_cd = item.item_cust_cd AND places.item_cd = item.item_cd AND places.item_rev_no = item.item_rev_no AND places.line_no = 1 AND places.item_proc_line_no = procs.line_no AND procs.deleted_flg = 0 \n");
        sql.append("WHERE item.deleted_flg = 0 \n");
        return sql;
    }

    public ItemEntity findOneByCode(String code){
        try{
           return jdbcTemplate.queryForObject(select().append("AND UPPER(REPLACE(item.item_cd, ' ', '')) = UPPER(REPLACE(?, ' ', '')) ").toString(), new BeanPropertyRowMapper<>(ItemEntity.class), code);
        }catch (EmptyResultDataAccessException ignored){
            return null;
        }
    }

    public List<ItemEntity> findAllByFilter(AutocompleteFilter filter) {
        StringBuilder sql = select()
                .append("AND (item.item_cd LIKE :search OR item.item_nm1 LIKE :search) ")
                .append("GROUP BY item.item_cd ORDER BY item.item_cd ASC ")
                .append("LIMIT :limit ");
        try {
            return namedParameterJdbcTemplate.query(
                    sql.toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(ItemEntity.class));
        }catch (EmptyResultDataAccessException ignored){
            return null;
        }
    }

    private StringBuilder selectPurchaseItem(){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT item.*, procs.proc_div, procs.proc_cd, places.work_place_cd, IFNULL(price.pur_item_cd,'') AS pur_item_cd, price.p_order_unit_nm, price.snp FROM m_items as item  \n");
        sql.append("INNER JOIN m_item_procs  as procs  ON procs.item_cust_cd  = item.item_cust_cd AND procs.item_cd  = item.item_cd AND procs.item_rev_no  = item.item_rev_no AND procs.line_no  = 1 AND procs.deleted_flg = 0 \n");
        sql.append("INNER JOIN m_item_places as places ON places.item_cust_cd = item.item_cust_cd AND places.item_cd = item.item_cd AND places.item_rev_no = item.item_rev_no AND places.line_no = 1 AND places.item_proc_line_no = procs.line_no AND procs.deleted_flg = 0 \n");
        sql.append("INNER JOIN m_purchase_prices AS price ON price.item_cust_cd = item.item_cust_cd AND price.item_cd  = item.item_cd AND price.item_rev_no  = item.item_rev_no AND price.deleted_flg = 0 AND price.effect_date <= "+Util.convertDateToNumeric(new Date())+" AND "+Util.convertDateToNumeric(new Date())+" <= price.exp_date \n");
        sql.append("WHERE item.deleted_flg = 0 \n");
        return sql;
    }
    
    public ItemEntity findOneByPurchaseItem(String code){
        try{
            return jdbcTemplate.queryForObject(selectPurchaseItem().append("AND UPPER(REPLACE(item.item_cd, ' ', '')) = UPPER(REPLACE(?, ' ', '')) ").toString(), new BeanPropertyRowMapper<>(ItemEntity.class), code);
        }catch (EmptyResultDataAccessException ignored){
            return null;
        }
    }

    public List<ItemEntity> findPurchaseItemAllByFilter(AutocompleteFilter filter, String inventory_group) {
        StringBuilder sql = selectPurchaseItem()
                .append("AND (price.pur_item_cd LIKE :search OR item.item_cd LIKE :search OR item.item_nm1 LIKE :search) " + (inventory_group != null && inventory_group.trim().length() > 0 ? "AND item.inventory_group = '" + inventory_group + "' " : ""))
                .append("GROUP BY price.pur_item_cd ORDER BY price.pur_item_cd ASC ")
                .append("LIMIT :limit ");
        try {
            return namedParameterJdbcTemplate.query(
                    sql.toString(),
                    new BeanPropertySqlParameterSource(filter),
                    new BeanPropertyRowMapper<>(ItemEntity.class));
        }catch (EmptyResultDataAccessException ignored){
            return null;
        }
    }
}
