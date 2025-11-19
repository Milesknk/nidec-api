package th.co.pentasol.pcs.purchase.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ComponentScan
@ConfigurationProperties(prefix = "pcs.default.config")
public class PcsConfig {
    private Integer effectDate;
    private String mybatisConfigMysql;
    private Integer expDate;
}
