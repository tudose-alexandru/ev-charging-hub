package org.example.service.interfaces;

import java.math.BigDecimal;

public interface IQuoteService {
    BigDecimal quote(String connectorType, short hour, BigDecimal kwh);
}
