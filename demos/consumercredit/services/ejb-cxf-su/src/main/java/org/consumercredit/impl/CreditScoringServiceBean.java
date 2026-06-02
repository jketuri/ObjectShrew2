package org.consumercredit.impl;

import org.consumercredit.service.CreditScoringService;
import org.consumercredit.value.CustomerData;
import org.consumercredit.value.CreditScore;

import javax.jws.WebService;

@WebService(serviceName = "CreditScoringService", targetNamespace = "http://org.consumercredit", endpointInterface = "org.consumercredit.service.CreditScoringService")
public class CreditScoringServiceBean implements CreditScoringService {

    public CreditScore getCreditScore(CustomerData customerData) {
        return null;
    }

}
