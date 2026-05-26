package com.sanms.test.cceserver.models;

import com.google.gson.annotations.SerializedName;

public class AccountQueryResponse {
    @SerializedName("AV4")
    private AV4Data aV4;
    
    public static class AV4Data {
        private String channel;
        private String creationDate;
        private String creationTime;
        private String creditorCCI;
        private String creditorId;
        private String creditorIdCode;
        private String creditorMobileNumber;
        private String creditorName;
        private String creditorParticipantCode;
        private String currency;
        private String debtorAddressLine;
        private String debtorId;
        private String debtorIdCode;
        private String debtorMobileNumber;
        private String debtorName;
        private String debtorParticipantCode;
        private String instructionId;
        private String responseCode;
        private String retrievalReferenteNumber;
        private String sameCustomerFlag;
        private String terminalId;
        private String trace;
        private String transactionType;
        
        // Getters and Setters
        public String getChannel() { return channel; }
        public void setChannel(String channel) { this.channel = channel; }
        public String getCreationDate() { return creationDate; }
        public void setCreationDate(String creationDate) { this.creationDate = creationDate; }
        public String getCreationTime() { return creationTime; }
        public void setCreationTime(String creationTime) { this.creationTime = creationTime; }
        public String getCreditorCCI() { return creditorCCI; }
        public void setCreditorCCI(String creditorCCI) { this.creditorCCI = creditorCCI; }
        public String getCreditorId() { return creditorId; }
        public void setCreditorId(String creditorId) { this.creditorId = creditorId; }
        public String getCreditorIdCode() { return creditorIdCode; }
        public void setCreditorIdCode(String creditorIdCode) { this.creditorIdCode = creditorIdCode; }
        public String getCreditorMobileNumber() { return creditorMobileNumber; }
        public void setCreditorMobileNumber(String creditorMobileNumber) { this.creditorMobileNumber = creditorMobileNumber; }
        public String getCreditorName() { return creditorName; }
        public void setCreditorName(String creditorName) { this.creditorName = creditorName; }
        public String getCreditorParticipantCode() { return creditorParticipantCode; }
        public void setCreditorParticipantCode(String creditorParticipantCode) { this.creditorParticipantCode = creditorParticipantCode; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public String getDebtorAddressLine() { return debtorAddressLine; }
        public void setDebtorAddressLine(String debtorAddressLine) { this.debtorAddressLine = debtorAddressLine; }
        public String getDebtorId() { return debtorId; }
        public void setDebtorId(String debtorId) { this.debtorId = debtorId; }
        public String getDebtorIdCode() { return debtorIdCode; }
        public void setDebtorIdCode(String debtorIdCode) { this.debtorIdCode = debtorIdCode; }
        public String getDebtorMobileNumber() { return debtorMobileNumber; }
        public void setDebtorMobileNumber(String debtorMobileNumber) { this.debtorMobileNumber = debtorMobileNumber; }
        public String getDebtorName() { return debtorName; }
        public void setDebtorName(String debtorName) { this.debtorName = debtorName; }
        public String getDebtorParticipantCode() { return debtorParticipantCode; }
        public void setDebtorParticipantCode(String debtorParticipantCode) { this.debtorParticipantCode = debtorParticipantCode; }
        public String getInstructionId() { return instructionId; }
        public void setInstructionId(String instructionId) { this.instructionId = instructionId; }
        public String getResponseCode() { return responseCode; }
        public void setResponseCode(String responseCode) { this.responseCode = responseCode; }
        public String getRetrievalReferenteNumber() { return retrievalReferenteNumber; }
        public void setRetrievalReferenteNumber(String retrievalReferenteNumber) { this.retrievalReferenteNumber = retrievalReferenteNumber; }
        public String getSameCustomerFlag() { return sameCustomerFlag; }
        public void setSameCustomerFlag(String sameCustomerFlag) { this.sameCustomerFlag = sameCustomerFlag; }
        public String getTerminalId() { return terminalId; }
        public void setTerminalId(String terminalId) { this.terminalId = terminalId; }
        public String getTrace() { return trace; }
        public void setTrace(String trace) { this.trace = trace; }
        public String getTransactionType() { return transactionType; }
        public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    }
    
    public AV4Data getAV4() { return aV4; }
    public void setAV4(AV4Data aV4) { this.aV4 = aV4; }
}