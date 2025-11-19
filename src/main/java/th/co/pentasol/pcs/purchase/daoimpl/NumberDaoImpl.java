package th.co.pentasol.pcs.purchase.daoimpl;

import javax.sql.DataSource;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import th.co.pentasol.pcs.purchase.entity.NumberEntity;

@Component
public class NumberDaoImpl{
    JdbcTemplate jdbcTemplate;
    NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    
    public NumberDaoImpl(DataSource dataSource) {
    	this.jdbcTemplate = new JdbcTemplate(dataSource);
    	this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
    }

    public NumberEntity findByReportCd(String reportCode){
        String sql = "SELECT * FROM m_numbers WHERE deleted_flg = 0 AND report_cd = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(NumberEntity.class), reportCode);
        }catch (EmptyResultDataAccessException ignored) {		
        	return null;
        }
    }

    public void updateSql(NumberEntity entity){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("UPDATE m_numbers SET ");
        sql.append("serial_no = :serialNo, ");
        sql.append("footer_string = :footerString, ");
        sql.append("format_yyyymmdd = :formatYyyymmdd, ");
        sql.append("yymmdd_digits = :yymmddDigits, ");
        sql.append("start_no = :startNo, ");
        sql.append("end_no = :endNo, ");
        sql.append("digits = :digits, ");
        sql.append("report_nm = :reportNm, ");
        sql.append("deleted_flg = 0, ");
        sql.append("user_id = :userId, ");
        sql.append("program_id = :programId, ");
        sql.append("modified_datetime = :createdDatetime ");
        sql.append("WHERE report_cd = :reportCd AND header_string = :headerString ");
        namedParameterJdbcTemplate.update(sql.toString(), new BeanPropertySqlParameterSource(entity));
    }

    public void insert(NumberEntity entity){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("INSERT INTO m_numbers SET ");
        sql.append("report_cd = :reportCd, ");
        sql.append("serial_no = :serialNo, ");
        sql.append("header_string = :headerString, ");
        sql.append("footer_string = :footerString, ");
        sql.append("format_yyyymmdd = :formatYyyymmdd, ");
        sql.append("yymmdd_digits = :yymmddDigits, ");
        sql.append("start_no = :startNo, ");
        sql.append("end_no = :endNo, ");
        sql.append("digits = :digits, ");
        sql.append("report_nm = :reportNm, ");
        sql.append("deleted_flg = 0, ");
        sql.append("user_id = :userId, ");
        sql.append("program_id = :programId, ");
        sql.append("created_datetime = :createdDatetime ");
        sql.append("ON DUPLICATE KEY UPDATE ");
        sql.append("serial_no = :serialNo, ");
        sql.append("footer_string = :footerString, ");
        sql.append("format_yyyymmdd = :formatYyyymmdd, ");
        sql.append("yymmdd_digits = :yymmddDigits, ");
        sql.append("start_no = :startNo, ");
        sql.append("end_no = :endNo, ");
        sql.append("digits = :digits, ");
        sql.append("report_nm = :reportNm, ");
        sql.append("deleted_flg = 0, ");
        sql.append("user_id = :userId, ");
        sql.append("program_id = :programId, ");
        sql.append("modified_datetime = :createdDatetime; ");
        namedParameterJdbcTemplate.update(sql.toString(), new BeanPropertySqlParameterSource(entity));
    }

}
