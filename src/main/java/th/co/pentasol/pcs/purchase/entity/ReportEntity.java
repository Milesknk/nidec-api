package th.co.pentasol.pcs.purchase.entity;

import lombok.Data;

@Data
public class ReportEntity {
    private String report_cd;
    private String customer;
    private String report_type;
    private String report_nm;
    private String report_file_name;
    private String report_template;
    private Integer excel_format_flg;
    private Integer pdf_format_flg;
    private String excel_sheet_name;
    private String excel_freeze_column;
    private Integer excel_freeze_row;
    private String form_no;
    private String form_effect_date;
    private String header_report;
    private String folder_path;
    private String file_date_format;
    private String content_type;
}
