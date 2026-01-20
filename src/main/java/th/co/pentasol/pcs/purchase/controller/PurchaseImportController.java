package th.co.pentasol.pcs.purchase.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.avalon.framework.service.ServiceException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import th.co.pentasol.pcs.purchase.component.Message;
import th.co.pentasol.pcs.purchase.model.AdjustStockModel;
import th.co.pentasol.pcs.purchase.model.KittingModel;
import th.co.pentasol.pcs.purchase.model.MaterialModel;
import th.co.pentasol.pcs.purchase.model.ReceivingModel;
import th.co.pentasol.pcs.purchase.model.UserInfo;
import th.co.pentasol.pcs.purchase.model.api.ApiResponse;
import th.co.pentasol.pcs.purchase.model.request.PurchaseFilterModel;
import th.co.pentasol.pcs.purchase.service.PurchaseImportService;
import th.co.pentasol.pcs.purchase.service.PurchaseService;

@RestController
@RequestMapping("v1/purchase")
public class PurchaseImportController extends AbsController{
    PurchaseImportService purchaseImportService;
    PurchaseService purchaseService;
    Message message;

    public PurchaseImportController(PurchaseImportService purchaseImportService, PurchaseService purchaseService, Message message) {
        this.purchaseImportService = purchaseImportService;
        this.purchaseService = purchaseService;
    	this.message = message;
    }
    
    @PostMapping(value = "/check/duplicate/receiving", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> checkDuplicateReceiving(HttpServletRequest request, @Valid @RequestBody List<ReceivingModel> saveList) throws Exception, ServiceException {
        UserInfo userInfo = getUserInfo(request);  
        return responseOK(purchaseImportService.checkDuplicateReceiving(saveList),message.getApiMessageInfo("",userInfo.getLocale()));
    }
    
    @PostMapping(value = "/import/receiving", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> importReceiving(HttpServletRequest request, @Valid @RequestBody List<ReceivingModel> saveList) throws Exception, ServiceException {
        UserInfo userInfo = getUserInfo(request);  
        return responseOK(purchaseImportService.importDataReceiving(userInfo, saveList), message.getSavedMessage(userInfo.getLocale()));
    }
    
    @PostMapping(value = "/save/material", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> saveMaterial(HttpServletRequest request, @Valid @RequestBody List<MaterialModel> saveList) throws Exception, ServiceException {
        UserInfo userInfo = getUserInfo(request);   
        return responseOK(purchaseImportService.exportList(userInfo, purchaseImportService.importDataMaterial(userInfo, saveList),""),
        		message.getSavedMessage(userInfo.getLocale()));
    }
    
    @PostMapping(value = "/save/kitting", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> saveKitting(HttpServletRequest request, @Valid @RequestBody List<KittingModel> saveList) throws Exception, ServiceException {
        UserInfo userInfo = getUserInfo(request);   
        return responseOK(purchaseImportService.importDataKitting(userInfo, saveList), message.getSavedMessage(userInfo.getLocale()));
    }
    
    @PostMapping(value = "/export", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> export(HttpServletRequest request, @Valid @RequestBody String impNo) throws Exception, ServiceException {
        UserInfo userInfo = getUserInfo(request);  
        return responseOK(purchaseImportService.exportList(userInfo,impNo,""), message.getSavedMessage(userInfo.getLocale()));
    }
    
    @PostMapping(value = "/search/receiving", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> searchReceiving(@RequestBody PurchaseFilterModel filter) throws Exception {
        Long rowCount = purchaseService.getTotalRecordByCondition(filter);
        if(rowCount > 0) return responseOK(purchaseService.getReceivingDataListByCondition(filter), rowCount, filter.getPageNo(), filter.getPageSize());
        return responseOK();
    }
    
    @PostMapping(value = "/search/kitting", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> searchKitting(@RequestBody PurchaseFilterModel filter) throws Exception, ServiceException {
        Long rowCount = purchaseService.getKittingTotalRecordByCondition(filter);
        if(rowCount > 0) return responseOK(purchaseService.getKittingDataListByCondition(filter), rowCount, filter.getPageNo(), filter.getPageSize());
        return responseOK();
    }
    
    @PostMapping(value = "/search/export", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> searchExport(@RequestBody PurchaseFilterModel filter) throws Exception, ServiceException {
        Long rowCount = purchaseService.getExportTotalRecordByCondition(filter);
        if(rowCount > 0) return responseOK(purchaseService.getExportDataListByCondition(filter), rowCount, filter.getPageNo(), filter.getPageSize());
        return responseOK();
    }
    
    @PostMapping(value = "/export/excel", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> exportAPIToExcel(HttpServletRequest request, @Valid @RequestBody PurchaseFilterModel filter) throws Exception, ServiceException {
        UserInfo userInfo = getUserInfo(request);  
        return responseOK(purchaseService.exportAPIToExcel(userInfo,filter,false,""));
    }
    
    @PostMapping(value = "/search/stock", produces = "application/json;charset=UTF-8")
    public ResponseEntity<ApiResponse> searchStock(@RequestBody PurchaseFilterModel filter) throws Exception, ServiceException {
        Long rowCount = purchaseService.getStockTotalRecordByCondition(filter);
        if(rowCount > 0) return responseOK(purchaseService.getStockDataListByCondition(filter), rowCount, filter.getPageNo(), filter.getPageSize());
        return responseOK();
    }
    
    @PostMapping(value = "/adjust/stock", produces = "application/json;charset=UTF-8") 
    public ResponseEntity<ApiResponse> adjustStock(HttpServletRequest request,@Valid @RequestBody List<AdjustStockModel> clearList) throws Exception, ServiceException {
        UserInfo userInfo = userService.getUserInfo(request);
        return responseOK(purchaseService.adjustStock(clearList, false, userInfo), message.getUpdatedMessage(userInfo.getLocale()));
    }
    
    @PostMapping(value = "/re-mapping", produces = "application/json;charset=UTF-8") 
    public ResponseEntity<ApiResponse> reMapping(HttpServletRequest request,@Valid @RequestBody AdjustStockModel data) throws Exception, ServiceException {
        UserInfo userInfo = userService.getUserInfo(request);
        return responseOK(purchaseService.reMapping(data,userInfo), message.getUpdatedMessage(userInfo.getLocale()));
    }
    
    @PostMapping(value = "/re-mapping-list", produces = "application/json;charset=UTF-8") 
    public ResponseEntity<ApiResponse> reMappingList(HttpServletRequest request,@Valid @RequestBody List<ReceivingModel> reMappingList) throws Exception, ServiceException {
        UserInfo userInfo = userService.getUserInfo(request);
        return responseOK(purchaseService.reMappingList(reMappingList,userInfo), message.getUpdatedMessage(userInfo.getLocale()));
    }
}
