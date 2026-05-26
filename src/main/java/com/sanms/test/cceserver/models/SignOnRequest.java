package com.sanms.test.cceserver.models;

import com.google.gson.annotations.SerializedName;

public class SignOnRequest {
    @SerializedName("SignOn1")
    private SignOn1Data signOn1;
    
    public static class SignOn1Data {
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
    
    public SignOn1Data getSignOn1() { return signOn1; }
    public void setSignOn1(SignOn1Data signOn1) { this.signOn1 = signOn1; }
}