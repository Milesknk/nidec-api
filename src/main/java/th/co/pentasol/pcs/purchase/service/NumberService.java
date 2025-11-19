package th.co.pentasol.pcs.purchase.service;

import lombok.extern.slf4j.Slf4j;
import th.co.pentasol.pcs.purchase.daoimpl.NumberDaoImpl;
import th.co.pentasol.pcs.purchase.entity.NumberEntity;
import th.co.pentasol.pcs.purchase.exception.ServiceException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

@Slf4j
@Service
public class NumberService {
    NumberDaoImpl numberDao;

    public NumberService(NumberDaoImpl numberDao) {
    	this.numberDao = numberDao;
    }
    
    public NumberEntity getNumberRunning(String reportCode, Date date, String userId, String programId) throws ServiceException {
        try {
            NumberEntity mainEntity = numberDao.findByReportCd(reportCode);
            if (!Objects.isNull(mainEntity)) {
                SimpleDateFormat dateFormat = new SimpleDateFormat(mainEntity.getFormatYyyymmdd(), Locale.ENGLISH);
                StringBuilder dateStr = new StringBuilder(dateFormat.format(((Date) date).getTime()));
                String numberCode = mainEntity.getReportCd().concat(dateStr.toString());
                String headerString = mainEntity.getHeaderString().concat(dateStr.toString()).concat(mainEntity.getFooterString());

                NumberEntity numberEntity = numberDao.findByReportCd(numberCode);
                if (Objects.isNull(numberEntity)) {
                    numberEntity = mainEntity;
                }
                numberEntity.setReportCd(numberCode);
                numberEntity.setHeaderString(headerString);
                numberEntity.setUserId(userId);
                numberEntity.setCreatedDatetime(new Date());
                numberEntity.setProgramId(programId);
                return numberEntity;
            }
        }catch (Exception ex){
            log.error(this.getClass().getName() + ".getNumberRunning", ex);
            throw ex;
        }
        return null;
    }

    public NumberEntity getRunningNo(String type, String userId, String programId) throws Exception{
        try {
            NumberEntity mainEntity = numberDao.findByReportCd(type);
            if (!Objects.isNull(mainEntity)) {
                SimpleDateFormat dateFormat = new SimpleDateFormat(mainEntity.getFormatYyyymmdd(), Locale.ENGLISH);
                StringBuilder dateStr = new StringBuilder(dateFormat.format(((Date) new Date()).getTime()));
                String numberCode = mainEntity.getReportCd().concat(dateStr.toString());
                String headerString = mainEntity.getHeaderString().concat(dateStr.toString()).concat(mainEntity.getFooterString());

                NumberEntity numberEntity = numberDao.findByReportCd(numberCode);
                if (Objects.isNull(numberEntity)) {
                    numberEntity = mainEntity;
                }


                numberEntity.setSerialNo(numberEntity.getSerialNo() + 1);

                String reportNo = headerString.concat(StringUtils.leftPad(Integer.toString(numberEntity.getSerialNo()), numberEntity.getDigits(), '0'));
                numberEntity.setReportNo(reportNo);
                numberEntity.setReportCd(numberCode);
                numberEntity.setHeaderString(headerString);
                numberEntity.setUserId(userId);
                numberEntity.setCreatedDatetime(new Date());
                numberEntity.setProgramId(programId);
                return numberEntity;
            }
        }catch (Exception ex){
            log.error(this.getClass().getName() + ".getRunningNo", ex);
            throw ex;
        }
        return null;
    }
}
