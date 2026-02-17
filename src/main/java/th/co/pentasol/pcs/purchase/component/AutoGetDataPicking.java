package th.co.pentasol.pcs.purchase.component;

import lombok.extern.slf4j.Slf4j;
import th.co.pentasol.pcs.purchase.daoimpl.PurchaseDaoImpl;
import th.co.pentasol.pcs.purchase.model.KittingModel;
import th.co.pentasol.pcs.purchase.model.UserInfo;
import th.co.pentasol.pcs.purchase.model.api.ApiMessage;
import th.co.pentasol.pcs.purchase.model.request.PurchaseFilterModel;
import th.co.pentasol.pcs.purchase.service.PurchaseService;
import th.co.pentasol.pcs.purchase.service.WebClientService;
import th.co.pentasol.pcs.purchase.util.DateTimeUtil;
import th.co.pentasol.pcs.purchase.util.MessageType;
import th.co.pentasol.pcs.purchase.util.NumberUtil;
import org.apache.avalon.framework.service.ServiceException;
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
public class AutoGetDataPicking extends WebClientService{
	     
    PurchaseFilterModel filter = new PurchaseFilterModel();
    PurchaseService purchase;
    public AutoGetDataPicking(PurchaseService purchase) {
		this.purchase = purchase;
	}

	//1 2 3 4 5 6 [1=Sec (0-59), 2=Min (0-59), 3=Hour (0-23), 4=Day of Month (0-31), 5=Month (1-12), 6=Day of Week (1-7)]
    @Scheduled(cron = "0 5 8 * * *") // 08:05
    public void AutoGetDataPickingFirstPart() throws ServiceException {
    	UserInfo user = new UserInfo();
    	user.setLocale(new Locale("en"));
    	user.setUserName("AutoGetDataPickingFirstPart");

    	filter.setFrom_date(DateTimeUtil.convertDateToyyyymmdd(DateTimeUtil.getPreviousDate(new Date()))); //yesterday 16:00:00 - today 07:59:59
  	  	filter.setFrom_time("160000");
    	filter.setTo_date(DateTimeUtil.convertDateToyyyymmdd(new Date()));
  	  	filter.setTo_time("75959");
  	    System.out.println("--------------------------AutoGetDataPickingFirstPart [08:05]--------------------------");	
  		try {
  			System.out.println("-------------Picking Start ["+filter.getFrom_date()+",  "+filter.getFrom_time()+" to "+filter.getFrom_date()+",  "+filter.getTo_time()+"]------------------");
			purchase.exportAPIToExcel(user,filter,true,"AutoGetDataPicking["+DateTimeUtil.convertDateToyyyymmdd(new Date())+"_0805]");
			System.out.println("-------------Picking End ["+filter.getFrom_date()+",  "+filter.getFrom_time()+" to "+filter.getFrom_date()+",  "+filter.getTo_time()+"]------------------");
  		}catch(Exception ex) {
  			System.out.println("-------------CATCH!!!!!!!!!!!!!!!!!!!!!!!!!------------------");
  			System.out.println(ex);

  		}
    	     
    }
        
    @Scheduled(cron = "0 5 12 * * *") // 12:05
    public void AutoGetDataPickingSecondPart() {
    	UserInfo user = new UserInfo();
    	user.setLocale(new Locale("en"));
    	user.setUserName("AutoGetDataPickingSecondPart");

    	filter.setFrom_date(DateTimeUtil.convertDateToyyyymmdd(new Date())); //today 08:00:00 - today 11:59:59
  	  	filter.setFrom_time("80000");
  	  	filter.setTo_date(DateTimeUtil.convertDateToyyyymmdd(new Date()));
  	  	filter.setTo_time("115959");
  	    System.out.println("--------------------------AutoGetDataPickingFirstPart [12:05]--------------------------");	
  		try {
  			System.out.println("-------------Picking Start ["+filter.getFrom_date()+",  "+filter.getFrom_time()+" to "+filter.getTo_time()+"]------------------");
			purchase.exportAPIToExcel(user,filter,true,"AutoGetDataPicking["+DateTimeUtil.convertDateToyyyymmdd(new Date())+"_1205]");
			System.out.println("-------------Picking End ["+filter.getFrom_date()+",  "+filter.getFrom_time()+" to "+filter.getTo_time()+"]------------------");
  		}catch(Exception ex) {
  			System.out.println("-------------CATCH!!!!!!!!!!!!!!!!!!!!!!!!!------------------");
  			System.out.println(ex);
  		}
    }
    
    @Scheduled(cron = "0 5 16 * * *") // 16:05
    public void AutoGetDataPickingThirdPart() {
    	UserInfo user = new UserInfo();
    	user.setLocale(new Locale("en"));
    	user.setUserName("AutoGetDataPickingThirdPart");

    	filter.setFrom_date(DateTimeUtil.convertDateToyyyymmdd(new Date()));  //today 12:00:00 - today 15:59:59
  	  	filter.setFrom_time("120000");
  	  	filter.setTo_date(DateTimeUtil.convertDateToyyyymmdd(new Date()));
  	  	filter.setTo_time("155959");
  	    System.out.println("--------------------------AutoGetDataPickingFirstPart [16:05]--------------------------");	
  		try {
  			System.out.println("-------------Picking Start ["+filter.getFrom_date()+",  "+filter.getFrom_time()+" to "+filter.getTo_time()+"]------------------");
			purchase.exportAPIToExcel(user,filter,true,"AutoGetDataPicking["+DateTimeUtil.convertDateToyyyymmdd(new Date())+"_1605]");
			System.out.println("-------------Picking End ["+filter.getFrom_date()+",  "+filter.getFrom_time()+" to "+filter.getTo_time()+"]------------------");
  		}catch(Exception ex) {
  			System.out.println("-------------CATCH!!!!!!!!!!!!!!!!!!!!!!!!!------------------");
  			System.out.println(ex);
  	  	}
    }
}
