package th.co.pentasol.pcs.purchase.model.api;

import lombok.Data;

@Data
public class FileResponse {
    private String fileId;
    private String contentType;
    private String fileType;
    private String fileName;
    private String filePath;
    private byte[] file;
    private String reportName;
}
