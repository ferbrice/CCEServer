package com.sanms.test.cceserver.models;

import com.google.gson.annotations.SerializedName;

public class TransferResponse {
    @SerializedName("CT4")
    private CT4Data cT4;
    
    public static class CT4Data {
        private int amount;
        private String channel;
        private String creationDate;
        private String creationTime;
        private String creditorCCI;
        private String creditorParticipantCode;
        private String currency;
        private String debtorCCI;
        private String debtorParticipantCode;
        private int feeAmount;
        private String instructionId;
        private int interbankSettlementAmount;
        private String responseCode;
        private String responseDate;
        private String responseTime;
        private String retrievalReferenteNumber;
        private String sameCustomerFlag;
        private String settlementDate;
        private String terminalId;
        private String trace;
        private String transactionReference;
        private String transactionType;
        
        // Getters and Setters
        public int getAmount() { return amount; }
        public void setAmount(int amount) { this.amount = amount; }
        public String getChannel() { return channel; }
        public void setChannel(String channel) { this.channel = channel; }
        public String getCreationDate() { return creationDate; }
        public void setCreationDate(String creationDate) { this.creationDate = creationDate; }
        public String getCreationTime() { return creationTime; }
        public void setCreationTime(String creationTime) { this.creationTime = creationTime; }
        public String getCreditorCCI() { return creditorCCI; }
        public void setCreditorCCI(String creditorCCI) { this.creditorCCI = creditorCCI; }
        public String getCreditorParticipantCode() { return creditorParticipantCode; }
        public void setCreditorParticipantCode(String creditorParticipantCode) { this.creditorParticipantCode = creditorParticipantCode; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public String getDebtorCCI() { return debtorCCI; }
        public void setDebtorCCI(String debtorCCI) { this.debtorCCI = debtorCCI; }
        public String getDebtorParticipantCode() { return debtorParticipantCode; }
        public void setDebtorParticipantCode(String debtorParticipantCode) { this.debtorParticipantCode = debtorParticipantCode; }
        public int getFeeAmount() { return feeAmount; }
        public void setFeeAmount(int feeAmount) { this.feeAmount = feeAmount; }
        public String getInstructionId() { return instructionId; }
        public void setInstructionId(String instructionId) { this.instructionId = instructionId; }
        public int getInterbankSettlementAmount() { return interbankSettlementAmount; }
        public void setInterbankSettlementAmount(int interbankSettlementAmount) { this.interbankSettlementAmount = interbankSettlementAmount; }
        public String getResponseCode() { return responseCode; }
        public void setResponseCode(String responseCode) { this.responseCode = responseCode; }
        public String getResponseDate() { return responseDate; }
        public void setResponseDate(String responseDate) { this.responseDate = responseDate; }
        public String getResponseTime() { return responseTime; }
        public void setResponseTime(String responseTime) { this.responseTime = responseTime; }
        public String getRetrievalReferenteNumber() { return retrievalReferenteNumber; }
        public void setRetrievalReferenteNumber(String retrievalReferenteNumber) { this.retrievalReferenteNumber = retrievalReferenteNumber; }
        public String getSameCustomerFlag() { return sameCustomerFlag; }
        public void setSameCustomerFlag(String sameCustomerFlag) { this.sameCustomerFlag = sameCustomerFlag; }
        public String getSettlementDate() { return settlementDate; }
        public void setSettlementDate(String settlementDate) { this.settlementDate = settlementDate; }
        public String getTerminalId() { return terminalId; }
        public void setTerminalId(String terminalId) { this.terminalId = terminalId; }
        public String getTrace() { return trace; }
        public void setTrace(String trace) { this.trace = trace; }
        public String getTransactionReference() { return transactionReference; }
        public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
        public String getTransactionType() { return transactionType; }
        public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    }
    
    public CT4Data getCT4() { return cT4; }
    public void setCT4(CT4Data cT4) { this.cT4 = cT4; }
}