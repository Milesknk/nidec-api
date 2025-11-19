package th.co.pentasol.pcs.purchase.component;


import lombok.extern.slf4j.Slf4j;
import th.co.pentasol.pcs.purchase.model.KittingModel;
import th.co.pentasol.pcs.purchase.model.UserInfo;
import th.co.pentasol.pcs.purchase.model.api.ApiMessage;
import th.co.pentasol.pcs.purchase.model.request.PurchaseFilterModel;
import th.co.pentasol.pcs.purchase.service.PurchaseImportService;
import th.co.pentasol.pcs.purchase.service.WebClientService;
import th.co.pentasol.pcs.purchase.util.DateTimeUtil;
import th.co.pentasol.pcs.purchase.util.MessageType;
import th.co.pentasol.pcs.purchase.util.NumberUtil;
import th.co.pentasol.pcs.purchase.util.Util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javassist.expr.NewArray;

import org.springframework.context.MessageSource;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;

@SuppressWarnings("all")
@Slf4j
@Component
public class AutoGetDataKitting extends WebClientService{
	      
        PurchaseFilterModel filter = new PurchaseFilterModel();
        PurchaseImportService purchase;
        static final String BASE_URL_NIDEC = "http://10.250.5.55/trace_npt/";
        static final String ENDPOINT_IMPORT_KITTING_WH = "api/tb_wh_request";
        
        public AutoGetDataKitting(PurchaseImportService purchase) {
			this.purchase = purchase;
		}

		//1 2 3 4 5 6 [1=Sec (0-59), 2=Min (0-59), 3=Hour (0-23), 4=Day of Month (0-31), 5=Month (1-12), 6=Day of Week (1-7)]
        //0 0 * * * * use this for run 8,9,10,11...23 every hours
        @Scheduled(cron = "0 1 * * * *")
        public void GetDataReceivingMaterialJobSch() {
        	boolean success = true;
        	List<KittingModel> dataList = new ArrayList<KittingModel>();//return from nidec
        	List<KittingModel> dataListimport = new ArrayList<KittingModel>();//return from pcs save to DB;
        	
        	UserInfo user = new UserInfo();
        	user.setLocale(new Locale("en"));
        	user.setUserName("AutoGetKitting");

	  	  	filter.setFrom_date(DateTimeUtil.convertDateToyyyyMMdd(LocalDateTime.now()));
	  	  	filter.setFrom_time(DateTimeUtil.convertDateToHHmmss(LocalDateTime.now().minusHours(1)));
	  	  	filter.setTo_date(DateTimeUtil.convertDateToyyyyMMdd(LocalDateTime.now()));
	  	  	filter.setTo_time(DateTimeUtil.convertDateToHHmmss(LocalDateTime.now()));
	  	  	
	  	    System.out.println("---AutoGetKitting---" + filter.getTo_time());	
	  	  	System.out.println("---Kitting Start Date " + filter.getFrom_date() + "--Time-- " + filter.getFrom_time() +"--to--" + filter.getTo_time());
	  	    
  	  		try {
  	  			ResponseEntity<List<KittingModel>> wh = webClient(BASE_URL_NIDEC).post().uri(ENDPOINT_IMPORT_KITTING_WH).bodyValue(filter).retrieve()
  	  														  .toEntity(new ParameterizedTypeReference<List<KittingModel>>() {}).block();
  	  			if(wh.getStatusCodeValue()==200) {
  	  				System.out.println("-------------Status Code From NIDEC - 200------------------");	  	  				
  	  				dataList = wh.getBody();
  	  				if(dataList.isEmpty()) System.out.println("-------------Success Kitting (No Data in Body)------------------");
  	  				else {
  	  					dataList = wh.getBody();
  	  					System.out.println("--------DataList Size Kitting-----------" + dataList.size());	  	  					
  	  					dataListimport =  purchase.importDataKitting(user, dataList);  	  					
  	  					if(dataListimport != null && dataListimport.size() > 0) System.out.println("-------Save Kitting Success------- ");
  	  					else System.out.println("------Fail to Save Kitting Data List-----");
  	  				}	      		   
  	  			}else System.out.println("-------------kitting not success(status code from NIDEC != 200)------------------");
  	  		}catch(Exception ex) {
  	  			System.out.println("-------------CATCH!!!!!!!!!!!!!!!!!!!!!!!!!------------------");
  	  			System.out.println(ex);
  	  		}
        }
}
