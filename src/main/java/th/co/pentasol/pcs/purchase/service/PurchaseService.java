package th.co.pentasol.pcs.purchase.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.*;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import th.co.pentasol.pcs.command.ifClass.CallEditStockInout;
import th.co.pentasol.pcs.purchase.component.Message;
import th.co.pentasol.pcs.purchase.configuration.PcsConfig;
import th.co.pentasol.pcs.purchase.daoimpl.NumberDaoImpl;
import th.co.pentasol.pcs.purchase.daoimpl.PurchaseDaoImpl;
import th.co.pentasol.pcs.purchase.daoimpl.ReportConfigDaoImpl;
import th.co.pentasol.pcs.purchase.entity.*;
import th.co.pentasol.pcs.purchase.exception.ServiceException;
import th.co.pentasol.pcs.purchase.model.*;
import th.co.pentasol.pcs.purchase.model.api.FileResponse;
import th.co.pentasol.pcs.purchase.model.request.PurchaseFilterModel;
import th.co.pentasol.pcs.purchase.util.*;
import javax.sql.DataSource;

@Service
public class PurchaseService {
	Message message;
    PurchaseDaoImpl purchaseDao;
    ReportConfigDaoImpl reportConfigDao;
    NumberService numberService;
    NumberDaoImpl numberDao;
    PcsConfig pcsConfig;
    DataSource dataSource;
    
    public PurchaseService( Message message, 
					        PurchaseDaoImpl purchaseDao,
					        ReportConfigDaoImpl reportConfigDao,
					        NumberService numberService,
					        NumberDaoImpl numberDao,
					        PcsConfig pcsConfig,
					        DataSource dataSource
						       ) {
        this.message = message;
        this.numberService = numberService;
        this.numberDao = numberDao;
        this.pcsConfig = pcsConfig;
        this.purchaseDao = purchaseDao;
        this.reportConfigDao = reportConfigDao;
        this.dataSource = dataSource;
    }
    
    public Long getTotalRecordByCondition(PurchaseFilterModel filter){
        return purchaseDao.countByFilter(filter);
    }
    
    public List<ReceivingModel> getReceivingDataListByCondition(PurchaseFilterModel filter){
    	List<ReceivingModel> dataList = purchaseDao.findAllByFilter(filter);
        Integer rowNo = (NumberUtil.convertToInteger(filter.getPageNo()) * NumberUtil.convertToInteger(filter.getPageSize())) + 1;
        for(ReceivingModel data : dataList) {
        	data.setRowNo(rowNo);
        	data.setRcv_date(data.getRcv_date().substring(0, 10));
        	data.setRcv_time(data.getRcv_time());
        	rowNo++;
        }
        return dataList;
    }

    public Long getKittingTotalRecordByCondition(PurchaseFilterModel filter){
        return purchaseDao.countKittingByFilter(filter);
    }
    
    public List<KittingModel> getKittingDataListByCondition(PurchaseFilterModel filter){
    	List<KittingModel> dataList = purchaseDao.findAllKittingByFilter(filter);
        Integer rowNo = (NumberUtil.convertToInteger(filter.getPageNo()) * NumberUtil.convertToInteger(filter.getPageSize())) + 1;
        for(KittingModel data : dataList) {
        	data.setRowNo(rowNo);
        	data.setCreated_date(data.getCreated_at().substring(0, 10));
        	data.setCreated_time(data.getCreated_at().substring(11, 19));
        	rowNo++;
        }
        return dataList;
    }
    
    public Long getExportTotalRecordByCondition(PurchaseFilterModel filter){
        return purchaseDao.countExportByFilter(filter);
    }
    
    public List<HashMap<String, Object>> getExportDataListByCondition(PurchaseFilterModel filter){ //for IT nidec too.
    	List<KittingModel> dataList = purchaseDao.findAllExportByFilter(filter);
    	List<HashMap<String, Object>> responseList = new ArrayList<HashMap<String,Object>>();
        Integer rowNo = (NumberUtil.convertToInteger(filter.getPageNo()) * NumberUtil.convertToInteger(filter.getPageSize())) + 1;
        if(!dataList.isEmpty()) {
        	for(KittingModel data : dataList) {
        		HashMap<String, Object> res = new HashMap<String, Object>();
            	data.setRowNo(rowNo);
            	data.setWh_date_str(data.getWh_date() == null ? "" : DateTimeUtil.convertDateToyyyyMMddHHmmss(DateTimeUtil.convertNumbericToDate(data.getWh_date())).substring(0, 10)+" "+data.getWh_time());
            	data.setPd_date_str(data.getPd_date() == null ? "" : DateTimeUtil.convertDateToyyyyMMddHHmmss(DateTimeUtil.convertNumbericToDate(data.getPd_date())).substring(0, 10)+" "+data.getPd_time());
            	data.setCreated_date(data.getCreated_at().substring(0, 10));
            	data.setCreated_time(data.getCreated_at().substring(11,19));
            	res.put("row_no",data.getRowNo());
            	res.put("kitting_no",data.getKitting_no());
            	res.put("id",data.getId());
            	res.put("rcv_link_no",data.getIssued_from_tag());
            	res.put("item_no",data.getItem_no());
            	res.put("part_code",data.getPart_code());
            	res.put("part_name",data.getPart_name());
            	res.put("quantity",data.getQty_requested());
            	res.put("rcv_inv",data.getRcv_inv());
            	res.put("material_slip",data.getMaterial_slip());
            	res.put("qty",data.getQty());
            	res.put("user_id",data.getUser_id());
            	res.put("created_date",data.getCreated_date());
            	res.put("created_time",data.getCreated_time());
            	res.put("createdDate",  DateTimeUtil.convertStringToDate(data.getCreated_at().substring(0, 10).replaceAll("-", "")));
            	res.put("createdTime", DateTimeUtil.convertyyyyMMddHHmmssFormatToDate(data.getCreated_at()));
            	res.put("number","");
            	res.put("pd_received",data.getPd_flg() == 1 ? "Y" : "N");
            	res.put("datetime_up",data.getCreated_date());
            	res.put("wh_check",data.getWh_flg() == 1 ? "Y" : "N");
            	res.put("wh_check_date",data.getWh_flg() == 1 ? data.getWh_date_str() :"");
            	res.put("pd_check",data.getPd_flg() == 1 ? "Y" : "N");
            	res.put("pd_check_date",data.getPd_flg() == 1 ? data.getPd_date_str() :"");
            	res.put("en_wh_check",data.getWh_flg() == 1 ? data.getWh_user() : "");
            	res.put("en_pd_check",data.getPd_flg() == 1 ? data.getPd_user() : "");
            	res.put("inv_num","");
            	res.put("rcv_flag",data.getReceived_flg() == 1 ? "Y" : "N");
            	res.put("remarks",data.getRemarks());
            	res.put("types",data.getTypes());
            	res.put("remarks_wh",data.getWh_remark());
            	res.put("remarks_pd",data.getPd_remark());
            	res.put("dwg_no",data.getDwg_no());
            	res.put("vender",data.getVd_name());
            	res.put("model",data.getModel());
            	res.put("product",data.getProduct());
            	res.put("sub_kitting_no","");
            	res.put("cause","");
            	res.put("part_group",data.getPart_group());
            	responseList.add(res);
            	rowNo++;
            }
        }
        return responseList;
    }
    
    public FileResponse exportAPIToExcel(UserInfo userInfo,PurchaseFilterModel filter,boolean auto,String reportName) throws ServiceException,Exception {
	    FileResponse fileResponse = new FileResponse();
	    
	    if(purchaseDao.checkExportPicking(filter)) {
	    	String sql = purchaseDao.sqlPicking(filter);
	    	ReportEntity reportConfig = reportConfigDao.getReportConfig("EXPORTAPI");
		    String pathResource = "classpath:report/ExportAPIReport.jasper";
		    
		    if (Objects.isNull(reportConfig)) throw new ServiceException(HttpStatus.INTERNAL_SERVER_ERROR.value(), message.getNotFoundConfigReportMessage(userInfo.getLocale()));
		    reportConfig.setReport_file_name(auto ? reportName+".xlsx" : reportConfig.getReport_cd()+".xlsx");
		    
		    try (Connection conn = dataSource.getConnection()){
		        DefaultResourceLoader loader = new DefaultResourceLoader();
		        Resource resource = loader.getResource(pathResource);
		        HashMap<String, Object> param = new HashMap<String, Object>();
		     
		        param.put("param_query", sql);
		        
		        String filePath = auto ?  "D:\\PCS_SAP\\"+reportConfig.getReport_file_name() : reportConfig.getFolder_path() + "\\" + reportConfig.getReport_file_name();
		        JasperPrint jasper = JasperFillManager.fillReport(resource.getInputStream(), param, conn);
		
		        ByteArrayOutputStream os = new ByteArrayOutputStream();
		        JRXlsxExporter exporter = ReportUtil.exportXlsx(jasper,null, reportConfig.getExcel_freeze_column(), reportConfig.getExcel_freeze_row());
		        
		        fileResponse.setFileId(UUID.randomUUID().toString());
		        fileResponse.setFileName(reportConfig.getReport_file_name());
		        fileResponse.setFilePath(filePath);
		        fileResponse.setFileType(reportConfig.getReport_type());
		        fileResponse.setContentType(reportConfig.getContent_type());
		
		        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(new File(filePath)));
		        exporter.exportReport();
		
		        os.close();
		    }	
		    return fileResponse;
	    }else throw new ServiceException(HttpStatus.CONFLICT.value(), message.getNotFoundMessage(userInfo.getLocale()));
	}
    
    public Long getStockTotalRecordByCondition(PurchaseFilterModel filter){
        return purchaseDao.countStockByFilter(filter);
    }
    
    public List<AdjustStockEntity> getStockDataListByCondition(PurchaseFilterModel filter){
    	List<AdjustStockEntity> dataList = purchaseDao.findAllStockByFilter(filter);
    	Integer rowNo;
    	if(filter.getPageNo() != null && filter.getPageSize() != null) {
    		rowNo = (NumberUtil.convertToInteger(filter.getPageNo()) * NumberUtil.convertToInteger(filter.getPageSize())) + 1;
    	}else rowNo = 0;    
        for(AdjustStockEntity data : dataList) {
        	data.setRowNo(rowNo);
        	rowNo++;
        }
        return dataList;
    }
    
    public Long reMapping(AdjustStockModel data, UserInfo userInfo) throws ServiceException{
    	int rowCount = 0;
		data.setUser_id(userInfo.getUserName());
		data.setProgram_id(this.getClass().getName() + ".reMapping");
		rowCount = purchaseDao.updateRFIDReceiving(data); 
		rowCount = purchaseDao.updateRcvLinkNoRFID(data); 
		if(rowCount > 0) return Long.parseLong(rowCount + "");
		else throw new ServiceException(HttpStatus.BAD_REQUEST.value(), message.getApiMessageError("clear.matching.rfid.not.success",userInfo.getLocale())); 	
    }
    
    public Long reMappingList(List<ReceivingModel> reMappingList, UserInfo userInfo) throws ServiceException{
    	int rowCount = 0;
    	for(ReceivingModel data : reMappingList) {
    		data.setUser_id(userInfo.getUserName());
    		data.setProgram_id(this.getClass().getName() + ".reMatching");
    		rowCount += purchaseDao.updateRFIDReceiving(data); 
    		rowCount += purchaseDao.updateRcvLinkNoRFID(data); 
    	}
		if(rowCount > 0) return Long.parseLong(rowCount + "");
		else throw new ServiceException(HttpStatus.BAD_REQUEST.value(), message.getApiMessageError("clear.matching.rfid.not.success",userInfo.getLocale())); 	
    }
    
    public Long adjustStock(List<AdjustStockModel> clearList, boolean receivedMenu, UserInfo userInfo) throws ServiceException{
		int rowCount = 0; 
		for(AdjustStockModel data : clearList) {
			boolean success = true;
	        String adjustLotNo = "";
	        NumberEntity adjustNumber = numberService.getNumberRunning(MnumberType.ADJUSTLOT.toString(), new Date(), userInfo.getUserName(), this.getClass().getName() + ".saveIssuedList");

	        if (!Objects.isNull(adjustNumber)) {
	        	adjustNumber.setSerialNo(adjustNumber.getSerialNo() + 1);
	            numberDao.insert(adjustNumber);
	            adjustLotNo = adjustNumber.getHeaderString().concat(StringUtils.leftPad(Integer.toString(adjustNumber.getSerialNo()), adjustNumber.getDigits(), '0'));
	        }
	        
	        String bat_no = adjustLotNo + "-" + rowCount + 1 ;
	        AdjustStockEntity lot = new AdjustStockEntity();
	        if(data.getInoutQtty() != null){
	        	lot.setSummary_no(adjustLotNo);
	        	lot.setMode_div(1);
	        	lot.setAdjust_type(data.getAdjustType());
	        	lot.setBat_sub_no(1);
	        	lot.setBat_no(bat_no);
	        	lot.setInout_no("");
	        	lot.setInout_div(data.getAdjustType().equalsIgnoreCase("OK") ? 81 : 82);
	        	lot.setInout_date(DateTimeUtil.convertDateToNumeric(new Date()));
	        	lot.setInout_ng_qtty(0.00);
	        	lot.setInout_time_act(DateTimeUtil.convertTimeToNumeric(String.valueOf(new Date().getTime()), 6));
	        	lot.setShift_div(0);
	        	lot.setStock_qtty_before(data.getAdjustType().equalsIgnoreCase("OK") ? data.getGoodStockQtty() : data.getNgStockQtty());
	        	lot.setCurrent_stock_qtty(data.getAdjustType().equalsIgnoreCase("OK") ? data.getAdjustQtty() : data.getAdjustNgQtty());
	        	lot.setLine_no(1);
	        	lot.setItem_cust_cd(data.getItemCustCd());
	        	lot.setItem_cd(data.getItemCode());
	        	lot.setItem_rev_no(data.getItemRevNo());
	        	lot.setProc_cd(data.getProcCode());
	        	lot.setPlace_cd(data.getPlaceCode());
	        	lot.setLot_no(data.getLotNo());
	        	lot.setAdjust_qtty(data.getAdjustQtty());
	        	lot.setInout_qtty(data.getInoutQtty());
	        	lot.setProgram_id(this.getClass().getName() + ".adjustStock");
	        	lot.setUser_id(userInfo.getUserName());	
	        	
	        	purchaseDao.insertAdjustIfStockInoutLot(lot);
	        	purchaseDao.insertStAdjust(lot);
	        	
	        	success &= new CallEditStockInout().callEditStockInout(lot.getBat_no(), "01", userInfo.getUserName(), pcsConfig.getMybatisConfigMysql());
			}
	        if(success) {
	        	if(data.getRcv_link_no() != null) {
	        		data.setRcv_result_qtty(new BigDecimal(data.getRcv_result_qtty().doubleValue() - data.getInoutQtty()));
		        	data.setRcv_remain_qtty(new BigDecimal(data.getGoodStockQtty() + data.getInoutQtty()));
		        	if(data.getRcv_remain_qtty().doubleValue() > 0) data.setFinished_flg(0);
		        	else data.setFinished_flg(1);
	        		data.setUser_id(userInfo.getUserName());
	        		data.setProgram_id(this.getClass().getName() + ".adjustStock");
	        		rowCount = purchaseDao.updateReceivingData(data, receivedMenu); 
	        		if(!receivedMenu) rowCount = purchaseDao.updateRFIDData(data); 
	        	}
        	}else throw new ServiceException(HttpStatus.BAD_REQUEST.value(), message.getApiMessageError("callinterface.invalid",userInfo.getLocale()));
		}
		if(rowCount > 0) return Long.parseLong(rowCount + "");
		else throw new ServiceException(HttpStatus.BAD_REQUEST.value(), message.getApiMessageError("clear.rfid.not.success",userInfo.getLocale())); 	
    }
}
