package com.ref.qi.exception;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.slf4j.MDC;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex) {
	    var pd = ProblemDetail.forStatus(409);
	    pd.setTitle("BusinessException");
	    pd.setDetail(ex.effectiveMessage());
	    pd.setProperty("code", ex.getError().name());
	    
        ex.getProperties().forEach(pd::setProperty);

        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        Optional.ofNullable(MDC.get("traceId")).ifPresent(tid -> pd.setProperty("traceId", tid));
	    
	    return ResponseEntity.status(409).body(pd);
	}
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneral(Exception ex) {
    	log.error("500", ex);
        var pd = ProblemDetail.forStatus(500);
        pd.setTitle("Exception");
        pd.setDetail("系統忙碌，請稍後再試喵~");
        return ResponseEntity.internalServerError().body(pd);
    }
}
