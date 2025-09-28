package com.foska.ecommerce.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

@EqualsAndHashCode
@Data
public class BusinessException extends RuntimeException {

    private final String msg;

}
