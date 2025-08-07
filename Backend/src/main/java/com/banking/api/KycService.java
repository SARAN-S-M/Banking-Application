package com.banking.api;

import com.banking.impl.KycServiceImpl;
import com.banking.pojo.Kyc;

public class KycService {
    public boolean checkKycStatus(int customerID) {
        KycServiceImpl kycServiceImpl = new KycServiceImpl();
        return kycServiceImpl.checkKycStatus(customerID);
    }

    public void addKycDetails(int customerId, Kyc kyc) {
        validateAadhaarNumber(kyc.getAadhaarNumber());
        validatePanNumber(kyc.getPanNumber());

        KycServiceImpl kycServiceImpl = new KycServiceImpl();
        kycServiceImpl.insertKycDetails(customerId, kyc.getAadhaarNumber(), kyc.getPanNumber());
    }

    public void validateAadhaarNumber(Long aadhaarNumber) {
        String aadhaarNumberStr = String.valueOf(aadhaarNumber);
        if (null == aadhaarNumber || !aadhaarNumberStr.matches("\\d{12}")) {
            throw new RuntimeException("Invalid Aadhaar Number. Aadhaar Number must be in 12 digit");
        }

        if (checkAadhaarNumberAlreadyExists(aadhaarNumber)) {
            throw new RuntimeException("Aadhaar Number already associated with another account");
        }
    }

    public void validatePanNumber(String panNUmber) {
        if (null == panNUmber || panNUmber.length() != 10) {
            throw new RuntimeException("Invalid Pan Number. Pan number must be in 10 digit");
        }

        if (checkPanNumberAlreadyExists(panNUmber)) {
            throw new RuntimeException("Pan Number already associated with another account");
        }
    }

    public boolean checkAadhaarNumberAlreadyExists(Long aadhaarNumber) {
        KycServiceImpl kycService = new KycServiceImpl();
        return kycService.checkAadharNumberAlreadyExists(aadhaarNumber);
    }

    public boolean checkPanNumberAlreadyExists(String panNumber) {
        KycServiceImpl kycService = new KycServiceImpl();
        return kycService.checkPanNumberAlreadyExists(panNumber);
    }
}
