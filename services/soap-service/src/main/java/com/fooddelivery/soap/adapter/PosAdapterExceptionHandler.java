package com.fooddelivery.soap.adapter;

import com.fooddelivery.soap.adapter.PosDtos.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.ws.client.WebServiceIOException;
import org.springframework.ws.client.WebServiceTransportException;
import org.springframework.ws.soap.client.SoapFaultClientException;

@RestControllerAdvice(basePackages = "com.fooddelivery.soap.adapter")
public class PosAdapterExceptionHandler {

    /** SOAP Fault -> REST error (mapping agreed with Person C). */
    @ExceptionHandler(SoapFaultClientException.class)
    public ResponseEntity<ApiError> onFault(SoapFaultClientException ex) {
        String code = ex.getFaultCode() == null ? "POS_ERROR" : ex.getFaultCode().getLocalPart();
        HttpStatus status = switch (code) {
            case "STOCK_UNAVAILABLE" -> HttpStatus.CONFLICT;          // 409
            case "RESTAURANT_NOT_FOUND" -> HttpStatus.NOT_FOUND;      // 404
            default -> HttpStatus.BAD_GATEWAY;                        // 502
        };
        return ResponseEntity.status(status)
                .body(new ApiError(status.getReasonPhrase(), ex.getFaultStringOrReason(), code));
    }

    /** POS unreachable / timeout. */
    @ExceptionHandler({WebServiceIOException.class, WebServiceTransportException.class})
    public ResponseEntity<ApiError> onUnavailable(Exception ex) {
        HttpStatus status = HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status)
                .body(new ApiError(status.getReasonPhrase(), "POS service is unreachable", "POS_SERVICE_UNAVAILABLE"));
    }
}