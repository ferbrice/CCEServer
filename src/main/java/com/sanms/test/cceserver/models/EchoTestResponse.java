package com.sanms.test.cceserver.models;

import com.google.gson.annotations.SerializedName;

public class EchoTestResponse {
    @SerializedName("ET2")
    private ET2Data eT2;
    
    public static class ET2Data {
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
    
    public ET2Data getET2() { return eT2; }
    public void setET2(ET2Data eT2) { this.eT2 = eT2; }
}