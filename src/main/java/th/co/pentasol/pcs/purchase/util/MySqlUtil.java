package th.co.pentasol.pcs.purchase.util;

import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("all")
public class MySqlUtil {
    public static String valueLike(String value){
        return Objects.isNull(value) ? "" : "%" + value.trim().replaceAll("'", "\'") + "%";
    }

    public static String valueLikeLeft(String value){
        return "%" + value.trim().replaceAll("'", "\'");
    }

    public static String valueLikeRight(String value){
        return value.trim().replaceAll("'", "\'") + "%";
    }

    public static String orderBy(String sortBy, String sortOrder) {
        if(!Objects.isNull(sortBy)){
               sortBy = " ORDER BY " + sortBy + " " + (Util.isNotEmpty(sortOrder) ? sortOrder.toUpperCase() + " " : "ASC ");
        }
        return sortBy;
    }

    public static String multipleOrderBy(List<String> multiSortBy, String sortOrder) {
        StringBuilder sortBy = new StringBuilder("");
        if(!Objects.isNull(multiSortBy)){
            int count = 0;
            sortBy.append("ORDER BY ");
            for(String sortField : multiSortBy){
                sortBy.append(sortField + " " + (Util.isNotEmpty(sortOrder) ? sortOrder.toUpperCase() + " " : "ASC "));
                if(count < multiSortBy.size()-1) sortBy.append(", ");
                else sortBy.append(" ");
                count++;
            }
        }
        return sortBy.toString();
    }

    public static String limit(String orderBy, Integer pageNo, Integer pageSize){
        if(NumberUtil.convertToInteger(pageSize) > 0) {
              Integer pageRow = (Objects.isNull(pageNo) ? 0 : pageNo) * (Objects.isNull(pageSize) ? 50 : pageSize);
              return (Objects.isNull(orderBy) || orderBy.trim().length() == 0 ? "" : orderBy) + " LIMIT " + pageRow + ", " + pageSize;
        }else return (Objects.isNull(orderBy) || orderBy.trim().length() == 0 ? "" : orderBy);
    }

    public static String limit(Integer pageNo, Integer pageSize){
        if(NumberUtil.convertToInteger(pageSize) > 0) {
                Integer pageRow = (Objects.isNull(pageNo) ? 0 : pageNo) * (Objects.isNull(pageSize) ? 50 : pageSize);
                return " LIMIT " + pageRow + ", " + pageSize;
        }else  return "";
    }

    public static String rowCountSql(String sql){
        StringBuilder sqlRowCount = new StringBuilder("\n");
        sqlRowCount.append("SELECT COUNT(1) FROM(\n");
        sqlRowCount.append(sql);
        sqlRowCount.append(") as count_row ");
        return sqlRowCount.toString();
    }

    public static String rowCountSql(StringBuilder sql){
        StringBuilder sqlRowCount = new StringBuilder("\n");
        sqlRowCount.append("SELECT COUNT(1) FROM(\n");
        sqlRowCount.append(sql);
        sqlRowCount.append(") as count_row ");
        return sqlRowCount.toString();
    }

    public static String getConditionSelected(List<String> dataList){
        StringBuilder selected = new StringBuilder();
        if(dataList != null && dataList.size() > 0){
            AtomicInteger count = new AtomicInteger(0);
            dataList.stream().forEach(data->{
                selected.append("'" + data + "' ");
                selected.append(dataList.size()-1 == count.get() ? "" : ", ");
                count.incrementAndGet();
            });
        }
        return selected.toString();
    }

    public static String getConditionIntSelected(List<Integer> dataList){
        StringBuilder selected = new StringBuilder();
        if(dataList != null && dataList.size() > 0){
            AtomicInteger count = new AtomicInteger(0);
            dataList.stream().forEach(data->{
                selected.append(data);
                selected.append(dataList.size()-1 == count.get() ? "" : ", ");
                count.incrementAndGet();
            });
        }
        return selected.toString();
    }

    public static String getConditionLongSelected(List<Long> dataList){
        StringBuilder selected = new StringBuilder();
        if(dataList != null && dataList.size() > 0){
            AtomicInteger count = new AtomicInteger(0);
            dataList.stream().forEach(data->{
                selected.append(data);
                selected.append(dataList.size()-1 == count.get() ? "" : ", ");
                count.incrementAndGet();
            });
        }
        return selected.toString();
    }

    public static int ConvertTimeToNumeric(String timestr, Integer size){
        int timeTonumeric = 0;
        if(timestr != null && timestr.trim().length() > 0){
            String time = timestr.trim().replaceAll(":", "");
            if(time.length() == size) return Util.convertToInteger(time);
            else if(time.length() > size) {
                time = timestr.trim().substring(0, 4).replaceAll(":", "");
                return  Util.convertToInteger(time);
            } if(time.length() < size){
                time = StringUtils.rightPad(time, size, '0');
                return Util.convertToInteger(time);
            }
        }
        return timeTonumeric;
    }

    public static int ConvertDateToNumeric(Object date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd", Locale.ENGLISH);
        if(date != null && !date.toString().equals("0")){
            StringBuilder datestr = new StringBuilder(formatter.format(((Date) date).getTime()));
            return Integer.parseInt(datestr.toString());
        }else return 0;
    }
}
