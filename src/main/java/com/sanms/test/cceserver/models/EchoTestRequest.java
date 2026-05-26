package com.sanms.test.cceserver.models;

import com.google.gson.annotations.SerializedName;

public class EchoTestRequest {
    @SerializedName("ET1")
    private ET1Data eT1;
    
    public static class ET1Data {
        private String participantCode;
        private String creationDate;
        private String creationTime;
        private String trace;
        
        public String getParticipantCode() { return participantCode; }
        public void setParticipantCode(String participantCode) { this.participantCode = participantCode; }
        public String getCreationDate() { return creationDate; }
        public void setCreationDate(String creationDate) { this.creationDate = creationDate; }
        public String getCreationTime() { return creationTime; }
        public void setCreationTime(String creationTime) { this.creationTime = creationTime; }
        public String getTrace() { return trace; }
        public void setTrace(String trace) { this.trace = trace; }
    }
    
    public ET1Data getET1() { return eT1; }
    public void setET1(ET1Data eT1) { this.eT1 = eT1; }
}