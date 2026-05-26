package com.sanms.test.cceserver.models;

import com.google.gson.annotations.SerializedName;

public class AccountQueryRequest {
    @SerializedName("AV1")
    private AV1Data aV1;
    
    public static class AV1Data {
        private String debtorParticipantCode;
        private String creditorParticipantCode;
        private String creationDate;
        private String creationTime;
        private String terminalId;
        private String retrievalReferenteNumber;
        private String trace;
        private String debtorName;
        private String debtorId;
        private String debtorIdCode;
        private String debtorAddressLine;
        private String debtorMobileNumber;
        private String transactionType;
        private String channel;
        private String creditorMobileNumber;
        private String creditorCCI;
        private String debtorTypeOfPerson;
        private String currency;
        
        // Getters and Setters
        public String getDebtorParticipantCode() { return debtorParticipantCode; }
        public void setDebtorParticipantCode(String debtorParticipantCode) { this.debtorParticipantCode = debtorParticipantCode; }
        public String getCreditorParticipantCode() { return creditorParticipantCode; }
        public void setCreditorParticipantCode(String creditorParticipantCode) { this.creditorParticipantCode = creditorParticipantCode; }
        public String getCreationDate() { return creationDate; }
        public void setCreationDate(String creationDate) { this.creationDate = creationDate; }
        public String getCreationTime() { return creationTime; }
        public void setCreationTime(String creationTime) { this.creationTime = creationTime; }
        public String getTerminalId() { return terminalId; }
        public void setTerminalId(String terminalId) { this.terminalId = terminalId; }
        public String getRetrievalReferenteNumber() { return retrievalReferenteNumber; }
        public void setRetrievalReferenteNumber(String retrievalReferenteNumber) { this.retrievalReferenteNumber = retrievalReferenteNumber; }
        public String getTrace() { return trace; }
        public void setTrace(String trace) { this.trace = trace; }
        public String getDebtorName() { return debtorName; }
        public void setDebtorName(String debtorName) { this.debtorName = debtorName; }
        public String getDebtorId() { return debtorId; }
        public void setDebtorId(String debtorId) { this.debtorId = debtorId; }
        public String getDebtorIdCode() { return debtorIdCode; }
        public void setDebtorIdCode(String debtorIdCode) { this.debtorIdCode = debtorIdCode; }
        public String getDebtorAddressLine() { return debtorAddressLine; }
        public void setDebtorAddressLine(String debtorAddressLine) { this.debtorAddressLine = debtorAddressLine; }
        public String getDebtorMobileNumber() { return debtorMobileNumber; }
        public void setDebtorMobileNumber(String debtorMobileNumber) { this.debtorMobileNumber = debtorMobileNumber; }
        public String getTransactionType() { return transactionType; }
        public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
        public String getChannel() { return channel; }
        public void setChannel(String channel) { this.channel = channel; }
        public String getCreditorMobileNumber() { return creditorMobileNumber; }
        public void setCreditorMobileNumber(String creditorMobileNumber) { this.creditorMobileNumber = creditorMobileNumber; }
        public String getCreditorCCI() { return creditorCCI; }
        public void setCreditorCCI(String creditorCCI) { this.creditorCCI = creditorCCI; }
        public String getDebtorTypeOfPerson() { return debtorTypeOfPerson; }
        public void setDebtorTypeOfPerson(String debtorTypeOfPerson) { this.debtorTypeOfPerson = debtorTypeOfPerson; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
    }
    
    public AV1Data getAV1() { return aV1; }
    public void setAV1(AV1Data aV1) { this.aV1 = aV1; }
}