package com.sanms.test.cceserver.server;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sanms.test.cceserver.config.ConfigLoader;
import com.sanms.test.cceserver.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class MessageProcessor {
    private static final Logger eventLogger = LoggerFactory.getLogger("EVENT_LOGGER");
    private final Gson gson = new Gson();
    private final ConfigLoader config;
    private final Map<String, Function<JsonObject, String>> handlers;
    
    public MessageProcessor() {
        this.config = ConfigLoader.getInstance();
        this.handlers = new HashMap<>();
        registerDefaultHandlers();
    }
    
    private void registerDefaultHandlers() {
        handlers.put("ET1", this::processEchoTest);
        handlers.put("SignOn1", this::processSignOn);
        handlers.put("AV1", this::processAccountQuery);
        handlers.put("CT1", this::processTransfer);
        eventLogger.info("Handlers registrados: ET1, SignOn1, AV1, CT1");
    }
    
    public void registerHandler(String messageType, Function<JsonObject, String> handler) {
        handlers.put(messageType, handler);
        eventLogger.info("Handler registrado para tipo de mensaje: {}", messageType);
    }
    
    public String processRequest(String payloadJson) {
        JsonObject request = gson.fromJson(payloadJson, JsonObject.class);
        
        for (Map.Entry<String, Function<JsonObject, String>> entry : handlers.entrySet()) {
            if (request.has(entry.getKey())) {
                eventLogger.info("Procesando request tipo: {}", entry.getKey());
                try {
                    return entry.getValue().apply(request);
                } catch (Exception e) {
                    eventLogger.error("Error procesando mensaje tipo {}: {}", entry.getKey(), e.getMessage(), e);
                    return createErrorResponse("98", "Error procesando mensaje: " + e.getMessage());
                }
            }
        }
        
        eventLogger.error("Tipo de mensaje desconocido: {}", request.keySet());
        return createErrorResponse("99", "Tipo de mensaje desconocido: " + request.keySet());
    }
    
    private String processEchoTest(JsonObject request) {
        EchoTestRequest req = gson.fromJson(request, EchoTestRequest.class);
        EchoTestResponse resp = new EchoTestResponse();
        EchoTestResponse.ET2Data data = new EchoTestResponse.ET2Data();
        
        data.setParticipantCode(config.getParticipantCode());
        data.setResponseDate(getCurrentDate());
        data.setResponseTime(getCurrentTime());
        data.setStatus("00");
        data.setTrace(req.getET1().getTrace());
        
        resp.setET2(data);
        
        eventLogger.debug("Echo Test procesado - Trace: {}", req.getET1().getTrace());
        return gson.toJson(resp);
    }
    
    private String processSignOn(JsonObject request) {
        SignOnRequest req = gson.fromJson(request, SignOnRequest.class);
        SignOnResponse resp = new SignOnResponse();
        SignOnResponse.SignOn2Data data = new SignOnResponse.SignOn2Data();
        
        data.setParticipantCode(config.getParticipantCode());
        data.setResponseDate(getCurrentDate());
        data.setResponseTime(getCurrentTime());
        data.setStatus("00");
        data.setTrace(req.getSignOn1().getTrace());
        
        resp.setSignOn2(data);
        
        eventLogger.debug("Sign On procesado - Trace: {}", req.getSignOn1().getTrace());
        return gson.toJson(resp);
    }
    
    private String processAccountQuery(JsonObject request) {
        AccountQueryRequest req = gson.fromJson(request, AccountQueryRequest.class);
        AccountQueryResponse resp = new AccountQueryResponse();
        AccountQueryResponse.AV4Data data = new AccountQueryResponse.AV4Data();
        
        data.setChannel(req.getAV1().getChannel());
        data.setCreationDate(req.getAV1().getCreationDate());
        data.setCreationTime(req.getAV1().getCreationTime());
        data.setCreditorCCI(config.getCreditorCCI());
        data.setCreditorId(req.getAV1().getDebtorId());
        data.setCreditorIdCode(req.getAV1().getDebtorIdCode());
        data.setCreditorMobileNumber(req.getAV1().getCreditorMobileNumber());
        data.setCreditorName(config.getCreditorName());
        data.setCreditorParticipantCode(req.getAV1().getCreditorParticipantCode());
        data.setCurrency(req.getAV1().getCurrency());
        data.setDebtorAddressLine(req.getAV1().getDebtorAddressLine());
        data.setDebtorId(req.getAV1().getDebtorId());
        data.setDebtorIdCode(req.getAV1().getDebtorIdCode());
        data.setDebtorMobileNumber(req.getAV1().getDebtorMobileNumber());
        data.setDebtorName(req.getAV1().getDebtorName());
        data.setDebtorParticipantCode(req.getAV1().getDebtorParticipantCode());
        data.setInstructionId(generateInstructionId(
            req.getAV1().getCreationDate(), 
            req.getAV1().getCreationTime(), 
            req.getAV1().getDebtorParticipantCode(),
            req.getAV1().getTrace()
        ));
        data.setResponseCode("00");
        data.setRetrievalReferenteNumber(req.getAV1().getRetrievalReferenteNumber());
        data.setSameCustomerFlag("M");
        data.setTerminalId(req.getAV1().getTerminalId());
        data.setTrace(req.getAV1().getTrace());
        data.setTransactionType(req.getAV1().getTransactionType());
        
        resp.setAV4(data);
        
        eventLogger.info("Consulta de cuenta procesada - Trace: {}, CreditorCCI: {}", 
            req.getAV1().getTrace(), config.getCreditorCCI());
        
        return gson.toJson(resp);
    }
    
    private String processTransfer(JsonObject request) {
        TransferRequest req = gson.fromJson(request, TransferRequest.class);
        TransferResponse resp = new TransferResponse();
        TransferResponse.CT4Data data = new TransferResponse.CT4Data();
        
        data.setAmount(req.getCT1().getAmount());
        data.setChannel(req.getCT1().getChannel());
        data.setCreationDate(req.getCT1().getCreationDate());
        data.setCreationTime(req.getCT1().getCreationTime());
        data.setCreditorCCI(req.getCT1().getCreditorCCI());
        data.setCreditorParticipantCode(req.getCT1().getCreditorParticipantCode());
        data.setCurrency(req.getCT1().getCurrency());
        data.setDebtorCCI(generateDebtorCCI(req.getCT1().getDebtorParticipantCode()));
        data.setDebtorParticipantCode(req.getCT1().getDebtorParticipantCode());
        data.setFeeAmount(req.getCT1().getFeeAmount());
        data.setInstructionId(generateInstructionId(
            req.getCT1().getCreationDate(),
            req.getCT1().getCreationTime(), 
            req.getCT1().getDebtorParticipantCode(),
            req.getCT1().getTrace()
        ));
        data.setInterbankSettlementAmount(req.getCT1().getAmount());
        data.setResponseCode("00");
        data.setResponseDate(getCurrentDate());
        data.setResponseTime(getCurrentTime());
        data.setRetrievalReferenteNumber(req.getCT1().getRetrievalReferenteNumber());
        data.setSameCustomerFlag(req.getCT1().getSameCustomerFlag());
        data.setSettlementDate(getNextBusinessDate());
        data.setTerminalId(req.getCT1().getTerminalId());
        data.setTrace(req.getCT1().getTrace());
        data.setTransactionReference(generateTransactionReference());
        data.setTransactionType(req.getCT1().getTransactionType());
        
        resp.setCT4(data);
        
        eventLogger.info("Transferencia procesada - Trace: {}, Amount: {}, CreditorParticipant: {}", 
            req.getCT1().getTrace(), req.getCT1().getAmount(), req.getCT1().getCreditorParticipantCode());
        
        return gson.toJson(resp);
    }
    
    private String createErrorResponse(String code, String message) {
        JsonObject error = new JsonObject();
        JsonObject errorData = new JsonObject();
        errorData.addProperty("responseCode", code);
        errorData.addProperty("responseMessage", message);
        errorData.addProperty("responseDate", getCurrentDate());
        errorData.addProperty("responseTime", getCurrentTime());
        error.add("Error", errorData);
        return gson.toJson(error);
    }
    
    private String getCurrentDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    }
    
    private String getCurrentTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
    }
    
    private String getNextBusinessDate() {
        return LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    }
    
    private String generateInstructionId(String creationDate, String creationTime, String participantCode, String trace) {
        String formattedTrace = "000000";
        if (trace != null) {
            String cleanTrace = trace.trim();
            try {
                int traceNum = Integer.parseInt(cleanTrace);
                formattedTrace = String.format("%06d", traceNum);
            } catch (NumberFormatException e) {
                if (cleanTrace.length() > 6) {
                    formattedTrace = cleanTrace.substring(cleanTrace.length() - 6);
                } else {
                    formattedTrace = String.format("%6s", cleanTrace).replace(' ', '0');
                }
            }
        }
        return creationDate + creationTime + participantCode + "8152" + formattedTrace;
    }
    
    private String generateDebtorCCI(String participantCode) {
        if ("0809".equals(participantCode)) {
            return "80911223344556677880";
        } else if ("0002".equals(participantCode)) {
            return "00299887766554433221";
        } else {
            return participantCode + "11223344556677880";
        }
    }
    
    private String generateTransactionReference() {
        return "REF" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
    
    public Map<String, Function<JsonObject, String>> getHandlers() {
        return new HashMap<>(handlers);
    }
}