package com.tokensystem.service;

import com.tokensystem.dao.ServiceDAO;
import com.tokensystem.dao.TokenDAO;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.Token;
import com.tokensystem.util.TokenSystemException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class TokenGenerator {
    private final TokenDAO tokenDAO;
    private final ServiceDAO serviceDAO;
    private final Map<Integer, AtomicInteger> serviceCounters = new ConcurrentHashMap<>();

    public TokenGenerator() {
        tokenDAO = new TokenDAO();
        serviceDAO = new ServiceDAO();
    }

    public Token generateToken(int serviceId, String customerName, String contact, String notes, Token.Priority priority) throws TokenSystemException {
        try {
            ServiceType service = serviceDAO.getServiceById(serviceId);
            if (service == null || !service.isActive()) {
                throw new TokenSystemException("Service not available");
            }
            int seq = getNextSequence(serviceId);
            String tokenNumber = generateTokenNumber(service.getServiceCode(), seq);
            Token token = new Token();
            token.setTokenNumber(tokenNumber);
            token.setService(service);
            token.setPriority(priority);
            token.setStatus(Token.Status.Waiting);
            token.setCustomerName(customerName);
            token.setContact(contact);
            token.setNotes(notes);
            // Insert into DB
            boolean created = tokenDAO.createToken(token);
            if (!created) {
                throw new TokenSystemException("Failed to create token in database");
            }
            return token;
        } catch (SQLException e) {
            throw new TokenSystemException("Token generation failed", e);
        }
    }

    private int getNextSequence(int serviceId) throws SQLException {
        AtomicInteger counter = serviceCounters.computeIfAbsent(serviceId, id -> {
            try {
                int lastSeq = tokenDAO.getLastSequenceForToday(id);
                return new AtomicInteger(lastSeq + 1);
            } catch (SQLException e) {
                return new AtomicInteger(1);
            }
        });
        return counter.getAndIncrement();
    }

    private String generateTokenNumber(String code, int seq) {
        String day = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        return code + "-" + day + String.format("%03d", seq);
    }

    public void resetCounter(int serviceId) {
        serviceCounters.put(serviceId, new AtomicInteger(1));
    }
}