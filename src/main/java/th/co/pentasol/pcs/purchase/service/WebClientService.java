package th.co.pentasol.pcs.purchase.service;

import java.util.function.Consumer;
//import javax.faces.context.FacesContext;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
//import th.co.pentasol.pcs.purchase.nidec.model.UserLoginModel;


public class WebClientService {
	
	public WebClient webClient(String baseUrl) {	
//		 DefaultUriBuilderFactory factory = new DefaultUriBuilderFactory();
//		 factory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.NONE);
//		 WebClient.builder().uriBuilderFactory(factory).build();
		return WebClient.builder().baseUrl(baseUrl) 
				.exchangeStrategies( ExchangeStrategies.builder() 
	            .codecs(configurer -> configurer.defaultCodecs()
	            .maxInMemorySize(5000 * 1024 * 1024)) // Max 16MB
	            .build()).defaultHeaders(httpHeaders()).build();
	}
	
	private Consumer<HttpHeaders> httpHeaders(){
//		UserLoginModel userLogin = (UserLoginModel) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("user");	
//		String locale =  (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("locale");		
		
        return headers -> {
        	headers.set("Content-Type", MediaType.APPLICATION_JSON_VALUE);
            headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
            headers.set("Accept-Language", "en");
//            if(!Objects.isNull(userLogin)) headers.add("Authorization", userLogin.getToken());
        };
    }
	
	
    public WebClient getWebClient(String baseUrl) {
//    	UserLoginModel userLogin = (UserLoginModel) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("user");	
//		String locale =  (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("locale");		
		
//		if(Objects.isNull(userLogin)) {
		  return WebClient.builder()
	                .baseUrl(baseUrl)
	                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)	                
	                .defaultHeader(HttpHeaders.ACCEPT_LANGUAGE, "en")
	                .build();
//		}else {
//	        return WebClient.builder()
//	                .baseUrl(baseUrl)
//	                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
//	                .defaultHeader(HttpHeaders.AUTHORIZATION, userLogin.getToken())
//	                .defaultHeader(HttpHeaders.ACCEPT_LANGUAGE, locale)
//	                .build();
//		}
    }


	
	public Mono<?> callPost(String baseUrl, String uri, Object bodyValues, Class<?> objectClass) throws Exception{
		Mono<?> response = webClient(baseUrl).post().uri(uri)
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.accept(MediaType.APPLICATION_JSON)
			    .bodyValue(bodyValues)
			    .exchangeToMono(apiResponse -> {			
			if (apiResponse.statusCode().equals(HttpStatus.OK) || apiResponse.statusCode().equals(HttpStatus.BAD_REQUEST)) {
				return apiResponse.bodyToMono(objectClass);
			} else if (apiResponse.statusCode().is4xxClientError()) {
				return Mono.just("Error response");
			} else {
				return apiResponse.createException().flatMap(Mono::error);
			}
		});
		
		return response;
	}
	
	public Mono<?> callGet(String baseUrl, String uri, Class<?> objectClass) throws Exception{
		Mono<?> response = webClient(baseUrl).get().uri(uri)
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.accept(MediaType.APPLICATION_JSON)
				.exchangeToMono(apiResponse -> {			
			if (apiResponse.statusCode().equals(HttpStatus.OK) || apiResponse.statusCode().equals(HttpStatus.BAD_REQUEST)) {
				return apiResponse.bodyToMono(objectClass);
			} else if (apiResponse.statusCode().is4xxClientError()) {
				return Mono.just("Error response");
			} else {
				return apiResponse.createException().flatMap(Mono::error);
			}
		});
		
		return response;
	}
	
	public Mono<?> callGet(String baseUrl, String uri, String value, Class<?> objectClass) throws Exception{
		Mono<?> response = webClient(baseUrl).get().uri(uriBuilder -> uriBuilder.path(uri).build(value))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.accept(MediaType.APPLICATION_JSON)
				.exchangeToMono(apiResponse -> {			
			if (apiResponse.statusCode().equals(HttpStatus.OK) || apiResponse.statusCode().equals(HttpStatus.BAD_REQUEST)) {
				return apiResponse.bodyToMono(objectClass);
			} else if (apiResponse.statusCode().is4xxClientError()) {
				return Mono.just("Error response");
			} else {
				return apiResponse.createException().flatMap(Mono::error);
			}
		});
		return response;
	}
	
	public Mono<?> callPostFormData(String baseUrl, String uri, MultiValueMap<String, HttpEntity<?>> map, Class<?> objectClass) throws Exception{
		
		Mono<?> response = webClient(baseUrl).post().uri(uri)
				.contentType(MediaType.MULTIPART_FORM_DATA)
				.accept(MediaType.APPLICATION_JSON)
			    .body(BodyInserters.fromMultipartData(map))
			    .exchangeToMono(apiResponse -> {			
			if (apiResponse.statusCode().equals(HttpStatus.OK) || apiResponse.statusCode().equals(HttpStatus.BAD_REQUEST)) {
				return apiResponse.bodyToMono(objectClass);
			} else if (apiResponse.statusCode().is4xxClientError()) {
				return Mono.just("Error response");
			} else {
				return apiResponse.createException().flatMap(Mono::error);
			}
		});
		
		return response;
	}	
}
