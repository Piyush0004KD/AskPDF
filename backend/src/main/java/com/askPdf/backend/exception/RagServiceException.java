package com.askPdf.backend.exception;

import com.askPdf.backend.rag_services.RagService;

public class RagServiceException extends RuntimeException{
    public RagServiceException(String message){
        super(message);
    }

    public RagServiceException(String message , Throwable cause){
        super(message,cause);
    }
}
