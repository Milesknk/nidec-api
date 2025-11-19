package th.co.pentasol.pcs.purchase.daoimpl;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.*;
import org.springframework.stereotype.Component;

import th.co.pentasol.pcs.purchase.entity.TrnImportDataEntity;
import th.co.pentasol.pcs.purchase.util.NumberUtil;

import java.util.List;

import javax.sql.DataSource;

@Component
public class TrnImportDataDaoImpl{
    NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    JdbcTemplate jdbcTemplate;

    public TrnImportDataDaoImpl(DataSource dataSource) {
    	this.jdbcTemplate = new JdbcTemplate(dataSource);
    	this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
    }
    
    public int[] insert(List<TrnImportDataEntity> entityList){
        String sql = "\n" +
                "INSERT INTO trn_import_data SET " +
                "imp_no = :impNo, " +
                "row_no = :rowNo, " +
                "column1  = :column1 , " +
                "column2  = :column2 , " +
                "column3  = :column3 , " +
                "column4  = :column4 , " +
                "column5  = :column5 , " +
                "column6  = :column6 , " +
                "column7  = :column7 , " +
                "column8  = :column8 , " +
                "column9  = :column9 , " +
                "column10 = :column10, " +
                "column11 = :column11, " +
                "column12 = :column12, " +
                "column13 = :column13, " +
                "column14 = :column14, " +
                "column15 = :column15, " +
                "column16 = :column16, " +
                "column17 = :column17, " +
                "column18 = :column18, " +
                "column19 = :column19, " +
                "column20 = :column20, " +
                "column21 = :column21, " +
                "column22 = :column22, " +
                "column23 = :column23, " +
                "column24 = :column24, " +
                "column25 = :column25, " +
                "column26 = :column26, " +
                "column27 = :column27, " +
                "column28 = :column28, " +
                "column29 = :column29, " +
                "column30 = :column30, " +
                "column31 = :column31, " +
                "column32 = :column32, " +
                "column33 = :column33, " +
                "column34 = :column34, " +
                "column35 = :column35, " +
                "user_id = :userId, " +
                "created_datetime = now(), " +
                "program_id = :programId";

        SqlParameterSource[] params = SqlParameterSourceUtils.createBatch(entityList.toArray());
        return namedParameterJdbcTemplate.batchUpdate(sql, params);
    }

    public List<TrnImportDataEntity> findByImportNo(String importNo){
        String sql = "SELECT * FROM trn_import_data WHERE imp_no = ? ORDER BY row_no  ASC";
        try{
                return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TrnImportDataEntity.class), importNo);
        } catch (EmptyResultDataAccessException ignored) {
                return null;
        }
    }

    public List<TrnImportDataEntity> findAllByColumn2NotEmpty(String importNo, int fromRowNo){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT trn.*, (SELECT row_no FROM trn_import_data WHERE imp_no = :importNo AND row_no > trn.row_no AND LENGTH(IFNULL(COLUMN2, '')) > 0 ORDER BY row_no ASC LIMIT 1) AS row_no_end\n");
        sql.append("FROM trn_import_data as trn\n");
        sql.append("WHERE imp_no = :importNo AND row_no >= :rowNo AND LENGTH(IFNULL(COLUMN1, '')) > 0 ORDER BY row_no ASC");
        SqlParameterSource  params = new MapSqlParameterSource()
                .addValue("importNo", importNo)
                .addValue("rowNo", fromRowNo);
        try{
            return namedParameterJdbcTemplate.query(sql.toString(), params, new BeanPropertyRowMapper<>(TrnImportDataEntity.class));
        }catch (EmptyResultDataAccessException ignored){
            return null;
        }
    }

    public List<TrnImportDataEntity> findAllByRowNo(String importNo, Integer fromRowNo, Integer toRowNo){
        String sql = "SELECT * FROM trn_import_data WHERE imp_no = :importNo AND row_no >= :fromRowNo " +
                (NumberUtil.convertToInteger(toRowNo) > 0 ? "AND row_no < :toRowNo" : "AND LENGTH(IFNULL(COLUMN1, '')) > 0 AND LENGTH(IFNULL(COLUMN9, '')) > 0") +
                " ORDER BY row_no ASC;";
        SqlParameterSource  params = new MapSqlParameterSource()
                .addValue("importNo", importNo)
                .addValue("fromRowNo", fromRowNo)
                .addValue("toRowNo", toRowNo);
        try{
            return namedParameterJdbcTemplate.query(sql, params, new BeanPropertyRowMapper<>(TrnImportDataEntity.class));
        }catch (EmptyResultDataAccessException ignored){
            return null;
        }
    }
}
