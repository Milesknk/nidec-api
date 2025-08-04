package th.co.pentasol.pcs.purchase.service;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import th.co.pentasol.pcs.purchase.component.Message;
import th.co.pentasol.pcs.purchase.configuration.JwtUtils;
import th.co.pentasol.pcs.purchase.entity.UserEntity;
import th.co.pentasol.pcs.purchase.exception.ServiceException;
import th.co.pentasol.pcs.purchase.model.UserInfo;
import th.co.pentasol.pcs.purchase.util.Util;
import th.co.pentasol.pcs.purchase.daoimpl.UserDaoImpl;

@Slf4j
@Service
public class UserService implements UserDetailsService {
	final UserDaoImpl userDao;
    final JwtUtils jwtUtils;
    final Message message;

    public UserService(UserDaoImpl userDao, JwtUtils jwtUtils, Message message) {
        this.userDao = userDao;
        this.jwtUtils = jwtUtils;
        this.message = message;
    }
    
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        UserEntity userEntity = userDao.findByUserName(userName);
        if(!Objects.isNull(userEntity)){
            return new User(userEntity.getUserName(), "", new ArrayList<>());
        }else{
            throw new UsernameNotFoundException(message.getMsg("msg.invalid.username.password", new Locale("en")));
        }
    }


    public UserInfo getUserInfo(HttpServletRequest request) throws ServiceException {
        try{
            String jwtToken = request.getHeader("Authorization");
            String username = jwtUtils.getUsernameFromToken(jwtToken);

            UserEntity userEntity = userDao.findByUserName(username);
            UserInfo user = new UserInfo();
            user.setUserId(userEntity.getUserId());
            user.setUserName(username);
            user.setLocale(request.getLocale());
            return user;
        }catch(Exception ex){
            log.error(Util.logErrorMsg(this.getClass().getName(), ex.getMessage()));
            throw new ServiceException(HttpStatus.UNAUTHORIZED.value(), message.getForbiddebMessage(request.getLocale()));
        }
    }

}