package th.co.pentasol.pcs.purchase.daoimpl;

import javax.sql.DataSource;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import th.co.pentasol.pcs.purchase.entity.ReportEntity;

@Component
public class ReportConfigDaoImpl{
    JdbcTemplate jdbcTemplate;

    public ReportConfigDaoImpl(DataSource dataSource) {
    	this.jdbcTemplate = new JdbcTemplate(dataSource);
    }
    
    public ReportEntity getReportConfig(String code){
        ReportEntity data = new ReportEntity();
        String sql = "SELECT report.*, (SELECT config_1 FROM pcs_config WHERE config_cd = 'FOLDER_UPLOAD' AND config_define_field = 0) AS folder_path, " +
                "CONCAT(REPLACE(report_nm, ' ', ''), DATE_FORMAT(NOW(), '%Y%m%d_%H%i%s')) AS report_file_name " +
                "FROM pcs_report AS report " +
                "WHERE report.report_cd = ?";
        try {
            data = jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(ReportEntity.class), code);
            if(data.getExcel_format_flg() == 1){
                data.setReport_file_name(data.getReport_file_name() + ".xlsx");
                data.setReport_type("xlsx");
                data.setContent_type("application/vnd.ms-excel");
            }else if(data.getPdf_format_flg() == 1){
                data.setReport_file_name(data.getReport_file_name() + ".pdf");
                data.setReport_type("pdf");
                data.setContent_type("application/pdf");
            }
            return data;
        }catch (EmptyResultDataAccessException ignored) {
            return null;
        }
    }
}
