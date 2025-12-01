package com.ref.qi.exception;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
	
	private static final long serialVersionUID = 414318476804560307L;
	
	private final BizError error;
    private final String customMessage;
    private final Map<String, Object> properties;

    public BusinessException(BizError error) {
        super(error.name());
        this.error = error;
        this.customMessage = null;
        this.properties = Collections.emptyMap();
    }
    
    public BusinessException(BizError error, String customMessage) {
        super(customMessage);
        this.error = error;
        this.customMessage = customMessage;
        this.properties = Collections.emptyMap();
    }
    
    public BusinessException(BizError error, String customMessage, Map<String, Object> props) {
        super(customMessage != null ? customMessage : error.name());
        this.error = Objects.requireNonNull(error, "error");
        this.customMessage = customMessage;
        this.properties = props == null || props.isEmpty() ? Map.of() : Map.copyOf(props);
    }
    
    public String effectiveMessage() {
        return (customMessage != null && !customMessage.isBlank())
                ? customMessage : error.defaultMessage();
    }
}