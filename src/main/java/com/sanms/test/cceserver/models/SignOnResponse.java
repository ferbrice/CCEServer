package com.sanms.test.cceserver.models;

import com.google.gson.annotations.SerializedName;

public class SignOnResponse {
    @SerializedName("SignOn2")
    private SignOn2Data signOn2;
    
    public static class SignOn2Data {
        private String participantCode;
        private String responseDate;
        private String responseTime;
        private String status;
        private String trace;
        
        public String getParticipantCode() { return participantCode; }
        public void setParticipantCode(String participantCode) { this.participantCode = participantCode; }
        public String getResponseDate() { return responseDate; }
        public void setResponseDate(String responseDate) { this.responseDate = responseDate; }
        public String getResponseTime() { return responseTime; }
        public void setResponseTime(String responseTime) { this.responseTime = responseTime; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getTrace() { return trace; }
        public void setTrace(String trace) { this.trace = trace; }
    }
    
    public SignOn2Data getSignOn2() { return signOn2; }
    public void setSignOn2(SignOn2Data signOn2) { this.signOn2 = signOn2; }
}