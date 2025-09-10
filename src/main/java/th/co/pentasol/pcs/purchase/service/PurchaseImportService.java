package th.co.pentasol.pcs.purchase.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.util.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import th.co.pentasol.pcs.purchase.entity.NumberEntity;
import th.co.pentasol.pcs.purchase.model.UserInfo;
import th.co.pentasol.pcs.purchase.util.DateTimeUtil;
import th.co.pentasol.pcs.purchase.util.MnumberType;
import th.co.pentasol.pcs.command.ifClass.CallEditStockInout;
import th.co.pentasol.pcs.purchase.component.Message;
import th.co.pentasol.pcs.purchase.configuration.PcsConfig;
import th.co.pentasol.pcs.purchase.daoimpl.ItemDaoImpl;
import th.co.pentasol.pcs.purchase.daoimpl.NumberDaoImpl;
import th.co.pentasol.pcs.purchase.daoimpl.PurchaseDaoImpl;
import th.co.pentasol.pcs.purchase.daoimpl.PurchasePriceDaoImpl;
import th.co.pentasol.pcs.purchase.daoimpl.ReportConfigDaoImpl;
import th.co.pentasol.pcs.purchase.daoimpl.TrnImportDataDaoImpl;
import th.co.pentasol.pcs.purchase.entity.*;
import th.co.pentasol.pcs.purchase.exception.ServiceException;
import th.co.pentasol.pcs.purchase.model.*;
import th.co.pentasol.pcs.purchase.model.api.FileResponse;
import th.co.pentasol.pcs.purchase.model.request.PurchaseFilterModel;
import th.co.pentasol.pcs.purchase.util.*;

import javax.sql.DataSource;

@Slf4j
@Service
public class PurchaseImportService {
	Message message;
    PurchaseDaoImpl purchaseDao;
    PurchasePriceDaoImpl purchasePriceDao;
    TrnImportDataDaoImpl importDataDao;
    NumberService numberService;
    NumberDaoImpl numberDao;
    ItemDaoImpl itemDao;
    ReportConfigDaoImpl reportConfigDao;
    DataSource dataSource;
    PcsConfig pcsConfig;
    
    public PurchaseImportService( Message message, 
						        PurchaseDaoImpl purchaseDao,
						        PurchasePriceDaoImpl purchasePriceDao,
								TrnImportDataDaoImpl importDataDao,
						        NumberService numberService,
						        NumberDaoImpl numberDao,
						        ItemDaoImpl itemDao,
						        ReportConfigDaoImpl reportConfigDao,
						        DataSource dataSource,
						        PcsConfig pcsConfig
						       ) {
        this.message = message;
        this.purchaseDao = purchaseDao;
        this.purchasePriceDao = purchasePriceDao;
		this.importDataDao = importDataDao;
        this.numberService = numberService;
        this.numberDao = numberDao;
        this.itemDao = itemDao;
        this.reportConfigDao = reportConfigDao;
        this.dataSource = dataSource;
        this.pcsConfig = pcsConfig;
    }
    
    public List<ReceivingModel> importDataReceiving(UserInfo userInfo, List<ReceivingModel> resultList) throws ServiceException{ 
        try {
            NumberEntity importNoEntity = numberService.getNumberRunning(MnumberType.IMPORTPURCHASE.toString(), new Date(), userInfo.getUserName(), this.getClass().getName() + ".importData");
            if(!Objects.isNull(importNoEntity)) {
                int serialNo   = importNoEntity.getSerialNo();
                importNoEntity.setSerialNo(importNoEntity.getSerialNo() + 1);
                numberDao.insert(importNoEntity);
                
                String importNo =  importNoEntity.getHeaderString().concat(StringUtils.leftPad(Integer.toString(importNoEntity.getSerialNo()), importNoEntity.getDigits(), '0'));
                List<TrnImportDataEntity> dataList = getSaveListToImportDataReceiving(resultList,importNo,userInfo.getUserName());

                if(Util.isNotEmpty(dataList)) {
                    int[] roweffect = importDataDao.insert(dataList);
                    if(roweffect.length > 0) {
                        List<PurchasePlanEntity> planList  = new ArrayList<PurchasePlanEntity>(); 
                        List<AdjustStockModel> stockList = new ArrayList<AdjustStockModel>();
                        List<ReceivingModel> saveList = new ArrayList<ReceivingModel>();
                        
                        List<TrnImportDataEntity> orderList = importDataDao.findAllByColumn2NotEmpty(importNo, 2);
						if(!Objects.isNull(orderList)){
							NumberEntity planNumber = numberService.getNumberRunning(MnumberType.PURCHASEPLAN.toString(), new Date(), userInfo.getUserName(), this.getClass().getName() + ".importData");
							if(!Objects.isNull(planNumber)) {
								String planNo = "";
								serialNo = planNumber.getSerialNo()+1;
								planNumber.setSerialNo(planNumber.getSerialNo() + orderList.size());
								numberDao.insert(planNumber);
								int rowNo = 1;
								int rowKey = 0;
								for (TrnImportDataEntity order : orderList) {
									order.setRowNo(rowNo);
									order.setCreatedDatetime(new Date());
									order.setValid(true);
									
									planNo = planNumber.getHeaderString().concat(StringUtils.leftPad(Integer.toString(serialNo), planNumber.getDigits(), '0')); 

									if(order.getColumn2() == null || order.getColumn2().isBlank() || order.getColumn10() == null || order.getColumn10().isBlank()
											|| order.getColumn11() == null || order.getColumn11().isBlank() || order.getColumn12() == null || order.getColumn12().isBlank()
											|| order.getColumn28() == null || order.getColumn28().isBlank()){
										order.setValid(false);
										order.setMessage(message.getMsgWithParams("msg.one.of.qty.feild.is.null", new String[]{order.getColumn8()}, userInfo.getLocale()));
									}

									PurchasePriceEntity purchasePriceEntity = null;
									ItemEntity itemEntity = itemDao.findOneByCode(order.getColumn9());
									if(Objects.isNull(itemEntity)) {
										order.setValid(false);
										order.setMessage(message.getMsg("msg.not.found.item", userInfo.getLocale()));
									}else {
										purchasePriceEntity = purchasePriceDao.findBySupplierAndItemAndDate("NIDEC", order.getColumn9(),DateTimeUtil.convertDateToNumeric(DateTimeUtil.convertStringToDateYYYYMMDD(order.getColumn18().substring(0, 9))));
										if(Objects.isNull(purchasePriceEntity)) {
											order.setValid(false);
											order.setMessage(message.getMsg("msg.not.found.purchase.price", userInfo.getLocale()));
										}
									}	
									
		                            PurchasePlanEntity planEntity = mapImportResulToEntity(order, itemEntity, purchasePriceEntity, planNo ,importNo); // New data
		                            
		                            // rowKey for result list
		                            // index for save list
		                            // serial for run number of plan list
		                            
		                            if(order.isValid()) { // Have item master & purchase price
	                                    resultList.get(rowKey).setValid("true");
	                                    saveList.add(resultList.get(rowKey));
	                                    int index = saveList.size()-1; // For save list
	                                    saveList.get(index).setUser_id(userInfo.getUserName());
	                                    
	                                    ReceivingModel data = purchaseDao.selectRcvData(resultList.get(rowKey).getRcv_no(), resultList.get(rowKey).getNew_rcv_link_no()); // * Active data
	                                    
	                                    boolean insertNewPur = true;
			                            if(data != null) { // Get API again
			                            	resultList.get(rowKey).setStatus("Updated success");
			                            	if(data.getReceived_flg() == 0) { // Receive yet
			                            		purchaseDao.deletePurData(data); // Delete old pur_data
			                            		data.setP_order_no(planEntity.getP_order_no()); // Set new pur data to save
			                            		saveList.set(index, getReceivingDataToSave(saveList.get(index), data, true, "[update(not received)]"));

			                            		resultList.get(rowKey).setMessage(message.getMsg("msg.success.updated.data.waiting.for.receive", userInfo.getLocale()));
			                            	}else { // Already received
		                            			if(data.getRcv_result_qtty() != null && data.getRcv_result_qtty().doubleValue() == 0 // Not issued and
		                            					&& (!saveList.get(index).getPart_code().equals(data.getPart_code()) // Change part code or
		                            							|| !saveList.get(index).getRcv_qty_of_box().equals(data.getRcv_result_qtty()))) { // Change qty of box
			                            			stockList.add(mapReceivingToAdjustStock(data)); // Map data to adjust list
			                            			data.setP_order_no(planEntity.getP_order_no()); // Set data to set to save list
			                            			data.setRcv_link_rev_no(data.getRcv_link_rev_no()+1);
				                            		saveList.set(index, getReceivingDataToSave(saveList.get(index), data, true, "[save next revision]")); // Set data in save list
				                            		resultList.get(rowKey).setMessage(message.getMsg("msg.success.updated.part.code.or.qtty.wating.for.receive.again", userInfo.getLocale()));
			                            		}else { // [Not change important data e.g. part code, qtty of box] or [Issued]
				                            		saveList.set(index, getReceivingDataToSave(saveList.get(index), data, false, "[update(issued)]"));
			                            			resultList.get(rowKey).setMessage(message.getMsg("msg.success.updated.data.already.issued", userInfo.getLocale()));
			                            			insertNewPur = false;
			                            		}
			                            	}
			                            }else { // Get API first time
		                                    resultList.get(rowKey).setStatus("Imported success");
		                                    resultList.get(rowKey).setMessage(message.getMsg("msg.success.saved.data", userInfo.getLocale()));
		                                    resultList.get(rowKey).setColor_style("status-qualified");
		                                    data = new ReceivingModel();
			                            	data.setP_order_no(planEntity.getP_order_no()); 
			                            	data.setRcv_link_rev_no(0);
		                            		saveList.set(index, getReceivingDataToSave(saveList.get(index), data, true, "[save next revision]")); // Set data in save list				             
			                            }
			                            if(insertNewPur) {
		                            		planEntity.setProgram_id(saveList.get(index).getProgramId());
		                            		planList.add(planEntity);
			                            }
		                            }else {
		                            	resultList.get(rowKey).setValid("false");
		                            	resultList.get(rowKey).setStatus("Can't import");
		                            	resultList.get(rowKey).setColor_style("status-unqualified");
		                            	resultList.get(rowKey).setMessage(message.getMsg("msg.save.data.unsuccess", userInfo.getLocale()) + order.getMessage());
		                            }
	                            	serialNo++;
	                                rowNo++;
	                                rowKey++;
                                }
                            }
                        }
						if(!stockList.isEmpty()) adjustStock(stockList, true, userInfo); // Adjust stock and clear old receiving data before
						if(!planList.isEmpty()) purchaseDao.savePlan(planList);
						if(!saveList.isEmpty()) purchaseDao.saveRcv(saveList);
                    }
					resultList.get(0).setP_order_no(importNo);
                }
            }
			System.out.println("************************************ ImportDataReceiving ***************************************");
        } catch (Exception ex) {
            log.error(this.getClass().getName() + ".importPurchase", ex);
        }
        return resultList;
    }
    
    public ReceivingModel getReceivingDataToSave(ReceivingModel data, ReceivingModel oldData, boolean initQtty, String programId) {
		data.setRcv_link_rev_no(oldData.getRcv_link_rev_no());
    	data.setP_order_no(oldData.getP_order_no());
		data.setRfid_no(oldData.getRfid_no());
		data.setReceived_flg(initQtty ? 0 : oldData.getReceived_flg());
		data.setRcv_plan_qtty(initQtty ? data.getRcv_qty_of_box() : oldData.getRcv_plan_qtty());
		data.setRcv_result_qtty(initQtty ? new BigDecimal(0) : oldData.getRcv_result_qtty());
		data.setRcv_remain_qtty(initQtty ? data.getRcv_qty_of_box() : oldData.getRcv_remain_qtty());
    	data.setProgram_id(this.getClass().getName()+".importDataReceiving" + programId);
    	return data;
    }
    
    public AdjustStockModel mapReceivingToAdjustStock(ReceivingModel data) {
    	AdjustStockModel stock = new AdjustStockModel();
    	stock.setItemCode(data.getPart_code());
    	stock.setItemRevNo("0");
    	stock.setItemCustCd("");
    	stock.setProcCode(data.getProc_cd());
    	stock.setLotNo(data.getLotNo()); // lot from pur_result
    	stock.setPlaceCode(data.getDelivery_place());
    	stock.setRcv_link_no(data.getRcv_link_no());
    	stock.setRcv_link_rev_no(data.getRcv_link_rev_no());
    	stock.setRcv_plan_qtty(data.getRcv_plan_qtty());
    	stock.setRcv_result_qtty(new BigDecimal(0.0));
    	stock.setRcv_remain_qtty(data.getRcv_plan_qtty());
    	stock.setGoodStockQtty(data.getRcv_plan_qtty().doubleValue());
    	stock.setAdjustQtty(0.0);
    	stock.setAdjustType("OK");
    	stock.setInoutQtty(0-data.getRcv_plan_qtty().doubleValue());
    	return stock;
    }
    
    public List<ReceivingModel> checkDuplicateReceiving(List<ReceivingModel> saveList) throws Exception {
    	for(int i = 0; i < saveList.size(); i++){
    		ReceivingModel data = purchaseDao.getDataReceiving(saveList.get(i).getRcv_no(),saveList.get(i).getNew_rcv_link_no());
    		if(data != null) {
    			saveList.get(i).setNew_rcv_link_no(data.getRcv_link_no());
    			saveList.get(i).setStatus("Already imported");
    			saveList.get(i).setMessage("");
    			saveList.get(i).setColor_style("status-proposal");
    		}else {
    			saveList.get(i).setStatus("Waiting");
    			saveList.get(i).setMessage("");
    			saveList.get(i).setColor_style("status-new");
    		}
    	}
        return saveList;
    }
    
    public List<TrnImportDataEntity> getSaveListToImportDataReceiving(List<ReceivingModel> saveList,String impNo,String userId) {
    	List<TrnImportDataEntity> dataList = new ArrayList<TrnImportDataEntity>();
    	int rowNo = 1;
    	for(int i=-1;i<saveList.size();i++) {
    		TrnImportDataEntity data = new TrnImportDataEntity();
    		data.setImpNo(impNo);
    		data.setColumn1(i==-1 ? "Receiving No.":saveList.get(i).getRcv_no());
    		data.setColumn2(i==-1 ? "Receiving Cav. Box":(saveList.get(i).getRcv_cavbox() == null ? "" : saveList.get(i).getRcv_cavbox().toString()));
    		data.setColumn3(i==-1 ? "Receiving Cav. No":saveList.get(i).getRcv_cavno());
    		data.setColumn4(i==-1 ? "Receiving Flag":saveList.get(i).getRcv_flag());
    		data.setColumn5(i==-1 ? "Receiving Flag Out":saveList.get(i).getRcv_flag_out());
    		data.setColumn6(i==-1 ? "Receiving Flag Print":saveList.get(i).getRcv_flag_print());
    		data.setColumn7(i==-1 ? "Receiving Label Flag Scan":saveList.get(i).getRcv_label_flagscan());
    		data.setColumn8(i==-1 ? "Receiving Link No.":saveList.get(i).getNew_rcv_link_no());
    		data.setColumn9(i==-1 ? "Receiving Part Code":saveList.get(i).getRcv_part_code());
    		data.setColumn10(i==-1 ? "Receiving QTY of Box":(saveList.get(i).getRcv_qty_of_box() == null ? "" : saveList.get(i).getRcv_qty_of_box().toString()));
    		data.setColumn11(i==-1 ? "Receiving QTY Balance":(saveList.get(i).getRcv_qtybalance() == null ? "" : saveList.get(i).getRcv_qtybalance().toString()));
    		data.setColumn12(i==-1 ? "Receiving QTY Print":(saveList.get(i).getRcv_qtyprint() == null ? "" : saveList.get(i).getRcv_qtyprint().toString()));
    		data.setColumn13(i==-1 ? "Receiving QTY Reject":(saveList.get(i).getRcv_qtyrej() == null ? "" : saveList.get(i).getRcv_qtyrej().toString()));
    		data.setColumn14(i==-1 ? "Receiving QTY UAI":(saveList.get(i).getRcv_qtyuai() == null ? "" : saveList.get(i).getRcv_qtyuai().toString()));
    		data.setColumn15(i==-1 ? "Receiving Remark":saveList.get(i).getRcv_remark());
    		data.setColumn16(i==-1 ? "Receiving Run Id":saveList.get(i).getRcv_run_id());
    		data.setColumn17(i==-1 ? "Receiving Running":saveList.get(i).getRcv_runing());
    		data.setColumn18(i==-1 ? "Receiving Date":saveList.get(i).getRcv_date().toString());
    		data.setColumn19(i==-1 ? "Receiving Time":saveList.get(i).getRcv_time().toString());
    		data.setColumn20(i==-1 ? "Receiving Emp Code":saveList.get(i).getRcv_emp_code());
    		data.setColumn21(i==-1 ? "Receiving Location Code":saveList.get(i).getRcv_locate_code());
    		data.setColumn22(i==-1 ? "Receiving Inventory":saveList.get(i).getRcv_inv());
    		data.setColumn23(i==-1 ? "Receiving User":saveList.get(i).getRcv_user());
    		data.setColumn24(i==-1 ? "Receiving Unit":saveList.get(i).getRcv_unit());
    		data.setColumn25(i==-1 ? "Receiving Pono":saveList.get(i).getRcv_pono());
    		data.setColumn26(i==-1 ? "Customer PN":saveList.get(i).getCust_pn());
    		data.setColumn27(i==-1 ? "Drawing No.":saveList.get(i).getDwg_no());
    		data.setColumn28(i==-1 ? "Receiving Lot Size":(saveList.get(i).getRcv_lot_size() == null ? "" : saveList.get(i).getRcv_lot_size().toString()));
    		data.setColumn29(i==-1 ? "Part Code":saveList.get(i).getPart_code());
    		data.setColumn30(i==-1 ? "Location Name":saveList.get(i).getLocate_name());
    		data.setColumn31(i==-1 ? "Model Code":saveList.get(i).getModel_code());
    		data.setColumn32(i==-1 ? "Model Name":saveList.get(i).getModel_name());
    		data.setColumn33(i==-1 ? "Group Code":saveList.get(i).getGroup_code());
    		data.setColumn34(i==-1 ? "Vendor Code":saveList.get(i).getRcv_vd_code());
    		data.setColumn35(i==-1 ? "Vendor Name":saveList.get(i).getVd_name());
    		data.setUserId(userId);
    		data.setProgramId(this.getClass().getName()+".importDataReceiving[save]");
    		data.setRowNo(rowNo);
    		dataList.add(data);
    		rowNo++;
    	}
    	return dataList;
    }
    
    private PurchasePlanEntity mapImportResulToEntity(TrnImportDataEntity order, ItemEntity itemEntity, PurchasePriceEntity purchasePriceEntity,String planNo,String impNo) throws JsonProcessingException {
        PurchasePlanEntity purchaseEntity = new PurchasePlanEntity();
        purchaseEntity.setP_order_no(planNo);
		purchaseEntity.setP_order_br_no(1);
		purchaseEntity.setProd_no("");
		purchaseEntity.setProd_sub_no(NumberUtil.convertToInteger(order.getRowNo()));
		purchaseEntity.setProd_sub_br_no(1);
		purchaseEntity.setDivision_cd("01");
		purchaseEntity.setFactory_cd_from("01");
		purchaseEntity.setProc_div(Objects.isNull(itemEntity) ? null : itemEntity.getProc_div());
		purchaseEntity.setItem_proc_line_no(1);
		purchaseEntity.setFactory_cd_to("01");
		purchaseEntity.setSupplier_cd(Objects.isNull(purchasePriceEntity) ? "" : purchasePriceEntity.getSupplier_cd());
		purchaseEntity.setSupplier_nm(Objects.isNull(purchasePriceEntity) ? "" : purchasePriceEntity.getSupplier_nm());
		purchaseEntity.setPayment_supplier_cd(Objects.isNull(purchasePriceEntity) ? "" : purchasePriceEntity.getSupplier_cd());
		purchaseEntity.setParent_item_proc_line_no(1);
		purchaseEntity.setItem_cust_cd(Objects.isNull(purchasePriceEntity) ? "" : purchasePriceEntity.getItem_cust_cd());
		purchaseEntity.setItem_cd(Objects.isNull(purchasePriceEntity) ? order.getColumn9() : purchasePriceEntity.getItem_cd());
		purchaseEntity.setItem_rev_no(Objects.isNull(purchasePriceEntity) ? "" : purchasePriceEntity.getItem_rev_no());
		purchaseEntity.setItem_nm1(Objects.isNull(purchasePriceEntity) ? "" : purchasePriceEntity.getItem_nm1());
		purchaseEntity.setPur_item_cd(order.getColumn9());
		purchaseEntity.setPlan_delivery_date(DateTimeUtil.convertDateToNumeric(DateTimeUtil.convertStringToDateYYYYMMDD(order.getColumn18().substring(0, 9))));
		purchaseEntity.setPlan_yyyymm(DateTimeUtil.convertDateToYearMonth(DateTimeUtil.convertStringToDateYYYYMMDD(order.getColumn18().substring(0, 9)))); //
		purchaseEntity.setOrder_date(purchaseEntity.getPlan_delivery_date());
		purchaseEntity.setPlan_start_date(purchaseEntity.getPlan_delivery_date());  	  
		purchaseEntity.setDelivery_place(Objects.isNull(itemEntity) ? null : itemEntity.getStock_place_cd());
		purchaseEntity.setPlan_qtty(NumberUtil.convertToBigDecimal(order.getColumn10()));
		purchaseEntity.setP_order_unit_nm(Objects.isNull(purchasePriceEntity) ? "" : purchasePriceEntity.getP_order_unit_nm());
		purchaseEntity.setRequest_qtty(purchaseEntity.getPlan_qtty());
		purchaseEntity.setP_order_unit_price(Objects.isNull(purchasePriceEntity) ? BigDecimal.ZERO : purchasePriceEntity.getP_order_unit_price());
		purchaseEntity.setVat_div(0);
		purchaseEntity.setP_order_price(Objects.isNull(purchaseEntity) ? BigDecimal.ZERO : purchaseEntity.getPlan_qtty().multiply(purchaseEntity.getP_order_unit_price()).setScale(3, RoundingMode.HALF_UP));//
		purchaseEntity.setP_order_price_exclude_vat(purchaseEntity.getP_order_price());//
		purchaseEntity.setCrcy_cd(Objects.isNull(purchasePriceEntity) ? "" : purchasePriceEntity.getCrcy_cd());
		purchaseEntity.setVat_amt(BigDecimal.ZERO);//
		purchaseEntity.setNo_unit_price_flg(0); 
		purchaseEntity.setRequest_remain(purchaseEntity.getPlan_qtty());
		purchaseEntity.setFixed_div(3);                             	 
		purchaseEntity.setPr_no(""); 
		purchaseEntity.setPr_line_no(null);
		purchaseEntity.setPo_no("");
		purchaseEntity.setStart_date(purchaseEntity.getPlan_delivery_date());
		purchaseEntity.setDelivery_date(purchaseEntity.getPlan_delivery_date());
		purchaseEntity.setProc_cd(Objects.isNull(itemEntity) ? "" : itemEntity.getProc_cd());
		purchaseEntity.setSnp(Objects.isNull(purchasePriceEntity) ? BigDecimal.ONE : purchasePriceEntity.getSnp());
		purchaseEntity.setShift_div(0);
		purchaseEntity.setPlan_qtty_p_order_unit(purchaseEntity.getPlan_qtty());
		purchaseEntity.setRequest_qtty_p_order_unit(purchaseEntity.getPlan_qtty());
		purchaseEntity.setRequest_remain_p_order_unit(purchaseEntity.getPlan_qtty());
		purchaseEntity.setS_order_no("");
		purchaseEntity.setS_order_br_no(1);
		purchaseEntity.setFinished_flg(0);
		purchaseEntity.setUser_id(order.getUserId());
		purchaseEntity.setCreated_datetime(order.getCreatedDatetime()); //
		purchaseEntity.setValid(order.isValid());
		purchaseEntity.setImpNo(impNo);
	 	return purchaseEntity;
     }
    
    public String importDataMaterial(UserInfo userInfo, List<MaterialModel> saveList) throws ServiceException{
        int[] roweffect = new int[] {};
        String importNo = "";
        
        try {
            NumberEntity importNoEntity = numberService.getNumberRunning(MnumberType.IMPORTMATERIAL.toString(), new Date(), userInfo.getUserName(), this.getClass().getName() + ".importDataMaterial");
            if(!Objects.isNull(importNoEntity)) {
                importNoEntity.setSerialNo(importNoEntity.getSerialNo() + 1);
                numberDao.insert(importNoEntity);

                importNo =  importNoEntity.getHeaderString().concat(StringUtils.leftPad(Integer.toString(importNoEntity.getSerialNo()), importNoEntity.getDigits(), '0'));
                List<TrnImportDataEntity> dataList = getSaveListToImportDataMaterial(saveList,importNo,userInfo.getUserName());

                if(Util.isNotEmpty(dataList)) {
                    roweffect = importDataDao.insert(dataList);
                }
            }
			System.out.println("**************************SUCCESS*********************************");
        } catch (Exception ex) {
            log.error(this.getClass().getName() + ".importDataMaterial", ex);
        }
        if(roweffect.length > 0) return importNo;
        else return "";
    }
    
    public List<KittingModel> importDataKitting(UserInfo userInfo, List<KittingModel> saveList) throws ServiceException{
        String importNo = "";
        
        try {
            NumberEntity importNoEntity = numberService.getNumberRunning(MnumberType.IMPORTKITTING.toString(), new Date(), userInfo.getUserName(), this.getClass().getName() + ".importDataMaterial");
            if(!Objects.isNull(importNoEntity)) {
                importNoEntity.setSerialNo(importNoEntity.getSerialNo() + 1);
                numberDao.insert(importNoEntity);

                importNo =  importNoEntity.getHeaderString().concat(StringUtils.leftPad(Integer.toString(importNoEntity.getSerialNo()), importNoEntity.getDigits(), '0'));
                List<TrnImportDataEntity> dataList = getSaveListToImportDataKitting(saveList,importNo,userInfo.getUserName());//add column list
                             
                if(Util.isNotEmpty(dataList)) {
                	int[] roweffect = importDataDao.insert(dataList);
                	if(roweffect.length > 0) {
                		List<TrnImportDataEntity> orderList = importDataDao.findAllByColumn2NotEmpty(importNo, 2);
                        if(!Objects.isNull(orderList)) {
                        	List<KittingModel> resultList = new ArrayList<KittingModel>();
                        	int rowKey = 0;
                        	for(TrnImportDataEntity order : orderList) {
                        		order.setUserId(userInfo.getUserName());
                        		order.setProgramId(this.getClass().getName()+".importDataKitting[save]");
                        		order.setValid(true);
                        		
                        		PurchasePriceEntity purchasePriceEntity = purchasePriceDao.findBySupplierAndItemAndDate("NIDEC", order.getColumn9(),DateTimeUtil.convertDateToNumeric(DateTimeUtil.convertStringToDateYYYYMMDD(order.getColumn20().substring(0, 9))));
                        		if(Objects.isNull(purchasePriceEntity)) {
            						order.setValid(false);
            						order.setMessage(message.getMsg("msg.not.found.sale.price", userInfo.getLocale()));
            					}
            					
            					ItemEntity itemEntity = Objects.isNull(purchasePriceEntity) ? null : itemDao.findOneByCode(purchasePriceEntity.getItem_cd());	
            					if(Objects.isNull(itemEntity)) {
            						order.setValid(false);
            						order.setMessage(message.getMsg("msg.not.found.item", userInfo.getLocale()));
            					}
            					
            					if(order.isValid()) {
                                    saveList.get(rowKey).setIssued_flg(0);
                                    saveList.get(rowKey).setUserId(userInfo.getUserName());
    	                    		saveList.get(rowKey).setProgramId(this.getClass().getName()+ (saveList.get(rowKey).getMessage() != null ? ".importDataKitting[update]":".importDataKitting[save]"));
                                    resultList.add(saveList.get(rowKey));
                                    saveList.get(rowKey).setStatus("Saved");
                                    saveList.get(rowKey).setValid("true");
                                    saveList.get(rowKey).setColor_style("status-proposal");
                                    saveList.get(rowKey).setMessage("Already Imported");
                                }else {
                                    saveList.get(rowKey).setStatus("Not save");
                                	saveList.get(rowKey).setValid("false");
                                	saveList.get(rowKey).setColor_style("status-unqualified");
                                	saveList.get(rowKey).setMessage(order.getMessage());
                                }
                        		rowKey++;
                        	}
                        	if(!resultList.isEmpty()) purchaseDao.saveKtg(resultList);
                        	saveList.get(0).setImpNo(importNo);
                        }
                	}
                }
            }
			System.out.println("**************************SUCCESS*********************************");
        } catch (Exception ex) {
        	log.error(this.getClass().getName() + ".importDataKitting", ex);
        }
        return saveList;
    }			
    
    public List<TrnImportDataEntity> getSaveListToImportDataMaterial(List<MaterialModel> saveList,String impNo,String userId) {
    	List<TrnImportDataEntity> dataList = new ArrayList<TrnImportDataEntity>();
    	int rowNo = 1;
    	for(int i=-1;i<saveList.size();i++) {
    		TrnImportDataEntity data = new TrnImportDataEntity();
    		data.setImpNo(impNo);
    		data.setColumn1(i==-1 ? "Material Loc. Id":saveList.get(i).getMat_loc_id());
    		data.setColumn2(i==-1 ? "Material No":saveList.get(i).getMaterial_no());
    		data.setColumn3(i==-1 ? "Storage Location ":saveList.get(i).getStorage_location());
    		data.setColumn4(i==-1 ? "Created at":saveList.get(i).getCreated_at());
    		data.setColumn5(i==-1 ? "Latest Inv":saveList.get(i).getLastet_inv());
    		data.setColumn6(i==-1 ? "Status Material":saveList.get(i).getStatus_material());
    		data.setUserId(userId);
    		data.setProgramId(this.getClass().getName()+"[getSaveListToImportDataMaterial]");
    		data.setRowNo(rowNo);
    		dataList.add(data);
    		rowNo++;
    	}
    	return dataList;
    }
    
    public List<TrnImportDataEntity> getSaveListToImportDataKitting(List<KittingModel> saveList,String impNo,String userId) {
    	List<TrnImportDataEntity> dataList = new ArrayList<TrnImportDataEntity>();
    	int rowNo = 1;
    	for(int i=-1;i<saveList.size();i++) {
    		TrnImportDataEntity data = new TrnImportDataEntity();
    		data.setImpNo(impNo);
    		data.setColumn1(i==-1 ? "Id":saveList.get(i).getId().toString());
    		data.setColumn2(i==-1 ? "Material Slip":saveList.get(i).getMaterial_slip());
    		data.setColumn3(i==-1 ? "Storage Location Sap":saveList.get(i).getStorage_location_sap());
    		data.setColumn4(i==-1 ? "Posting Date":saveList.get(i).getPosting_date());
    		data.setColumn5(i==-1 ? "Document Date":saveList.get(i).getDcument_date());
    		data.setColumn6(i==-1 ? "User Login":saveList.get(i).getUser_login());
    		data.setColumn7(i==-1 ? "Kitting No.":saveList.get(i).getKitting_no());
    		data.setColumn8(i==-1 ? "Part Group":saveList.get(i).getPart_group());
    		data.setColumn9(i==-1 ? "Part Code":saveList.get(i).getPart_code());
    		data.setColumn10(i==-1 ? "QTY":saveList.get(i).getQty().toString());
    		data.setColumn11(i==-1 ? "Shift":saveList.get(i).getShift());
    		data.setColumn12(i==-1 ? "PD Receive":saveList.get(i).getPd_receive());
    		data.setColumn13(i==-1 ? "Remarks":saveList.get(i).getRemarks());
    		data.setColumn14(i==-1 ? "Types":saveList.get(i).getTypes());
    		data.setColumn15(i==-1 ? "Product":saveList.get(i).getProduct());
    		data.setColumn16(i==-1 ? "Model":saveList.get(i).getModel());
    		data.setColumn17(i==-1 ? "Department Requested":saveList.get(i).getDepartment_requested());
    		data.setColumn18(i==-1 ? "Name Request":saveList.get(i).getName_request());
    		data.setColumn19(i==-1 ? "Name Approved":saveList.get(i).getName_approved());
    		data.setColumn20(i==-1 ? "Created at":saveList.get(i).getCreated_at());
    		data.setColumn21(i==-1 ? "Item No.":(Objects.isNull(saveList.get(i).getItem_no()) ? null : saveList.get(i).getItem_no().toString()));
    		data.setColumn22(i==-1 ? "Part Name":saveList.get(i).getPart_name());
    		data.setColumn23(i==-1 ? "QTY Requested":(Objects.isNull(saveList.get(i).getQty_requested()) ? null :saveList.get(i).getQty_requested().toString()));
    		data.setColumn24(i==-1 ? "Remark":saveList.get(i).getRemark());
    		data.setColumn25(i==-1 ? "Rev":saveList.get(i).getRev());
    		data.setUserId(userId);
    		data.setProgramId(this.getClass().getName()+".importDataKitting[save]");
    		data.setRowNo(rowNo);
    		dataList.add(data);
    		rowNo++;
    	}
    	return dataList;
    }
    
    public FileResponse exportList(UserInfo userInfo, String impNo,String typeRequest) throws Exception {
	    FileResponse fileResponse = new FileResponse();
	    ReportEntity reportConfig = new ReportEntity();
	    String pathResource = "";
	    String sql = "";
	    if(impNo.equals("")) {
	    	throw new ServiceException(HttpStatus.INTERNAL_SERVER_ERROR.value(), message.getNotImportMessage(userInfo.getLocale()));
	    }else if(impNo.startsWith("IMP_MAT")) {
	    	sql = purchaseDao.selectDataFromTrn(impNo).toString();
	    	reportConfig = reportConfigDao.getReportConfig("MATERIAL");
	    	pathResource = "classpath:report/MaterialReport.jasper";
	    }else if(impNo.startsWith("IMP_PUR")) {
	    	sql = purchaseDao.selectReceivingDataFromTrn(impNo).toString();
	    	reportConfig = reportConfigDao.getReportConfig("RECEIVING");
	    	pathResource = "classpath:report/ReceivingReport.jasper";
	    }else if(impNo.startsWith("IMP_KIT")) {
	    	sql = purchaseDao.selectKittingDataFromTrn(impNo).toString();
	    	reportConfig = reportConfigDao.getReportConfig("KITTING");
	    	pathResource = "classpath:report/KittingReport.jasper";
	    }
	    
	    if (Objects.isNull(reportConfig)) {
	        throw new ServiceException(HttpStatus.INTERNAL_SERVER_ERROR.value(), message.getNotFoundConfigReportMessage(userInfo.getLocale()));
	    }
	    
	    try (Connection conn = dataSource.getConnection()){
	        DefaultResourceLoader loader = new DefaultResourceLoader();
	        Resource resource = loader.getResource(pathResource);
	        HashMap<String, Object> param = new HashMap<String, Object>();
	        param.put("param_query", sql);
	        System.out.println("==============================REPORT SQL==============================");
	        System.out.println(sql);
	        System.out.println("======================================================================");
	     
	        String filePath = reportConfig.getFolder_path() + "\\" + reportConfig.getReport_file_name()+".xlsx";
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
    
    public List<HashMap<String, Object>> getExportDataListByCondition(PurchaseFilterModel filter){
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
	        if(data.getInoutQtty() > 0 || data.getInoutQtty() < 0 ){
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
    
    public Long reMapping(AdjustStockModel data, UserInfo userInfo) throws ServiceException{
    	int rowCount = 0;
		data.setUser_id(userInfo.getUserName());
		data.setProgram_id(this.getClass().getName() + ".reMapping");
		rowCount = purchaseDao.updateRFIDReceiving(data); 
		rowCount = purchaseDao.updateRcvLinkNoRFID(data); 
		if(rowCount > 0) return Long.parseLong(rowCount + "");
		else throw new ServiceException(HttpStatus.BAD_REQUEST.value(), message.getApiMessageError("clear.mapping.rfid.not.success",userInfo.getLocale())); 	
    }
    
    public Long reMappingList(List<ReceivingModel> reMappingList, UserInfo userInfo) throws ServiceException{
    	int rowCount = 0;
    	for(ReceivingModel data : reMappingList) {
    		data.setUser_id(userInfo.getUserName());
    		data.setProgram_id(this.getClass().getName() + ".reMapping");
    		rowCount = purchaseDao.updateRFIDReceiving(data); 
    		rowCount = purchaseDao.updateRcvLinkNoRFID(data); 
    	}
		if(rowCount > 0) return Long.parseLong(rowCount + "");
		else throw new ServiceException(HttpStatus.BAD_REQUEST.value(), message.getApiMessageError("clear.mapping.rfid.not.success",userInfo.getLocale())); 	
    }
}
