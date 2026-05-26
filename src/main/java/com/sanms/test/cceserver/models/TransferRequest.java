package com.sanms.test.cceserver.models;

import com.google.gson.annotations.SerializedName;

public class TransferRequest {
    @SerializedName("CT1")
    private CT1Data cT1;
    
    public static class CT1Data {
        private String debtorParticipantCode;
        private String creditorParticipantCode;
        private String creationDate;
        private String creationTime;
        private String messageTypeId;
        private String terminalId;
        private String retrievalReferenteNumber;
        private String trace;
        private String channel;
        private int amount;
        private String currency;
        private String referenceTransactionId;
        private String transactionType;
        private int feeAmount;
        private String feeCode;
        private String applicationCriteria;
        private String debtorTypeOfPerson;
        private String debtorName;
        private String debtorIdCode;
        private String debtorId;
        private String debtorCCI;
        private String creditorName;
        private String creditorMobileNumber;
        private String creditorCCI;
        private String sameCustomerFlag;
        private String purposeCode;
        
        // Getters and Setters
        public String getDebtorParticipantCode() { return debtorParticipantCode; }
        public void setDebtorParticipantCode(String debtorParticipantCode) { this.debtorParticipantCode = debtorParticipantCode; }
        public String getCreditorParticipantCode() { return creditorParticipantCode; }
        public void setCreditorParticipantCode(String creditorParticipantCode) { this.creditorParticipantCode = creditorParticipantCode; }
        public String getCreationDate() { return creationDate; }
        public void setCreationDate(String creationDate) { this.creationDate = creationDate; }
        public String getCreationTime() { return creationTime; }
        public void setCreationTime(String creationTime) { this.creationTime = creationTime; }
        public String getMessageTypeId() { return messageTypeId; }
        public void setMessageTypeId(String messageTypeId) { this.messageTypeId = messageTypeId; }
        public String getTerminalId() { return terminalId; }
        public void setTerminalId(String terminalId) { this.terminalId = terminalId; }
        public String getRetrievalReferenteNumber() { return retrievalReferenteNumber; }
        public void setRetrievalReferenteNumber(String retrievalReferenteNumber) { this.retrievalReferenteNumber = retrievalReferenteNumber; }
        public String getTrace() { return trace; }
        public void setTrace(String trace) { this.trace = trace; }
        public String getChannel() { return channel; }
        public void setChannel(String channel) { this.channel = channel; }
        public int getAmount() { return amount; }
        public void setAmount(int amount) { this.amount = amount; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public String getReferenceTransactionId() { return referenceTransactionId; }
        public void setReferenceTransactionId(String referenceTransactionId) { this.referenceTransactionId = referenceTransactionId; }
        public String getTransactionType() { return transactionType; }
        public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
        public int getFeeAmount() { return feeAmount; }
        public void setFeeAmount(int feeAmount) { this.feeAmount = feeAmount; }
        public String getFeeCode() { return feeCode; }
        public void setFeeCode(String feeCode) { this.feeCode = feeCode; }
        public String getApplicationCriteria() { return applicationCriteria; }
        public void setApplicationCriteria(String applicationCriteria) { this.applicationCriteria = applicationCriteria; }
        public String getDebtorTypeOfPerson() { return debtorTypeOfPerson; }
        public void setDebtorTypeOfPerson(String debtorTypeOfPerson) { this.debtorTypeOfPerson = debtorTypeOfPerson; }
        public String getDebtorName() { return debtorName; }
        public void setDebtorName(String debtorName) { this.debtorName = debtorName; }
        public String getDebtorIdCode() { return debtorIdCode; }
        public void setDebtorIdCode(String debtorIdCode) { this.debtorIdCode = debtorIdCode; }
        public String getDebtorId() { return debtorId; }
        public void setDebtorId(String debtorId) { this.debtorId = debtorId; }
        public String getDebtorCCI() { return debtorCCI; }
        public void setDebtorCCI(String debtorCCI) { this.debtorCCI = debtorCCI; }
        public String getCreditorName() { return creditorName; }
        public void setCreditorName(String creditorName) { this.creditorName = creditorName; }
        public String getCreditorMobileNumber() { return creditorMobileNumber; }
        public void setCreditorMobileNumber(String creditorMobileNumber) { this.creditorMobileNumber = creditorMobileNumber; }
        public String getCreditorCCI() { return creditorCCI; }
        public void setCreditorCCI(String creditorCCI) { this.creditorCCI = creditorCCI; }
        public String getSameCustomerFlag() { return sameCustomerFlag; }
        public void setSameCustomerFlag(String sameCustomerFlag) { this.sameCustomerFlag = sameCustomerFlag; }
        public String getPurposeCode() { return purposeCode; }
        public void setPurposeCode(String purposeCode) { this.purposeCode = purposeCode; }
    }
    
    public CT1Data getCT1() { return cT1; }
    public void setCT1(CT1Data cT1) { this.cT1 = cT1; }
}