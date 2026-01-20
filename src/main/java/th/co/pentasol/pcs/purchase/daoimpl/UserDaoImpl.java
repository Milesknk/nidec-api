package th.co.pentasol.pcs.purchase.daoimpl;

import javax.sql.DataSource;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import th.co.pentasol.pcs.purchase.entity.UserEntity;
import th.co.pentasol.pcs.purchase.util.MySqlUtil;

@Component
public class UserDaoImpl{
    private JdbcTemplate jdbcTemplate;

    public UserDaoImpl(DataSource dataSource) {
    	this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    private StringBuilder selectUserSql(){
        StringBuilder sql = new StringBuilder("\n");
        sql.append("SELECT mus.*, mrl.role_nm, mft.fact_ennm as factory, mst.sect_nm as section, (SELECT user_fname FROM m_user WHERE user_name = mus.modified_id) as modified_by \n");
        sql.append("FROM m_user as mus \n");
        sql.append("LEFT JOIN m_roles   as mrl ON mrl.role_id = mus.role_id \n");
        sql.append("LEFT JOIN m_factory as mft ON mft.fact_cd = mus.user_fact_cd \n");
        sql.append("LEFT JOIN m_section as mst ON mst.sect_cd = mus.user_sect_cd AND mst.sect_fact_cd = mus.user_fact_cd \n");
        sql.append("WHERE mus.deleted_flg = 0 AND mst.deleted_flg = 0 ");
        return sql;
    }

    public UserEntity findByUserName(String userName){
        UserEntity data = null;
        StringBuilder sql = selectUserSql().append("AND mus.user_name = ? ");
        if(jdbcTemplate.queryForObject(MySqlUtil.rowCountSql(sql), Integer.class, userName) > 0) {
            return jdbcTemplate.queryForObject(sql.toString(), new BeanPropertyRowMapper<>(UserEntity.class), userName);
        }
        return data;
    }

}
