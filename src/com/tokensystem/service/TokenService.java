package com.tokensystem.service;

import com.tokensystem.dao.TokenDAO;
import com.tokensystem.model.Token;
import com.tokensystem.util.TokenSystemException;

import java.sql.SQLException;
import java.util.List;

public class TokenService {
    private TokenDAO tokenDAO;

    public TokenService() {
        this.tokenDAO = new TokenDAO();
    }

    public List<Token> getWaitingTokens() throws TokenSystemException {
        try {
            return tokenDAO.getTokensByStatus(Token.Status.Waiting);
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to get waiting tokens", e);
        }
    }


}