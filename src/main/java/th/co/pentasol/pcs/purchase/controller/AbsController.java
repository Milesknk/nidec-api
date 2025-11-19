package th.co.pentasol.pcs.purchase.controller;

import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import th.co.pentasol.pcs.purchase.component.Message;
import th.co.pentasol.pcs.purchase.exception.ServiceException;
import th.co.pentasol.pcs.purchase.model.UserInfo;
import th.co.pentasol.pcs.purchase.model.api.ApiMessage;
import th.co.pentasol.pcs.purchase.model.api.ApiPaginator;
import th.co.pentasol.pcs.purchase.model.api.ApiResponse;
import th.co.pentasol.pcs.purchase.service.UserService;
import th.co.pentasol.pcs.purchase.util.Util;


public class AbsController{

    @Autowired
    UserService userService;
    @Autowired
    Message message;

    public ResponseEntity<ApiResponse> responseOK(){
        return new ResponseEntity<>(new ApiResponse(), HttpStatus.OK);
    }


    public ResponseEntity<ApiResponse> responseOK(Object data){
        ApiResponse apiResponse = new ApiResponse(data);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    public ResponseEntity<ApiResponse> responseOK(ApiMessage message){
        List<ApiMessage> messageList = new ArrayList<>();
        messageList.add(message);

        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setMessages(messageList);
        apiResponse.setData(null);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    public ResponseEntity<ApiResponse> responseOK(Object data, ApiMessage message){
        List<ApiMessage> messageList = new ArrayList<>();
        messageList.add(message);

        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setMessages(messageList);
        apiResponse.setData(data);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    public ResponseEntity<ApiResponse> response(HttpStatus httpStatus, Object data, ApiMessage message){
        List<ApiMessage> messageList = new ArrayList<>();
        messageList.add(message);

        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setStatus(httpStatus.value());
        apiResponse.setMessages(messageList);
        apiResponse.setData(data);
        return new ResponseEntity<>(apiResponse, httpStatus);
    }

    public ResponseEntity<ApiResponse> responseOK(Object data, Long totalRecords, Integer pageNo, Integer pageSize){
        ApiResponse apiResponse = new ApiResponse();

        ApiPaginator paginator = new ApiPaginator();
        paginator.setCurrentPage(pageNo);
        paginator.setPageSize(pageSize);
        paginator.setTotalPage(Util.calculateTotalPage(totalRecords, pageSize));
        paginator.setTotalRecord(totalRecords.intValue());

        apiResponse.setPaginator(paginator);
        apiResponse.setData(data);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    public UserInfo getUserInfo(HttpServletRequest request) throws ServiceException {
        return userService.getUserInfo(request);
    }
}
