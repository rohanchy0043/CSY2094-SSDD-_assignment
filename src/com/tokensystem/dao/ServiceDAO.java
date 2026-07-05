package com.tokensystem.dao;

import com.tokensystem.database.DatabaseConnection;
import com.tokensystem.model.ServiceType;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {
    private final Connection connection;
    private static final List<ServiceType> fallbackServices = new ArrayList<>();
    private static boolean fallbackInitialized = false;

    public ServiceDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
        initializeFallbackServices();
    }

    public boolean createService(ServiceType service) throws SQLException {
        if (connection == null) {
            int nextId = fallbackServices.stream().mapToInt(ServiceType::getServiceId).max().orElse(0) + 1;
            service.setServiceId(nextId);
            service.setSuspended(false);
            fallbackServices.add(service);
            return true;
        }

        try {
            String sql = "INSERT INTO service_types (service_code, service_name, is_active, is_suspended) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, service.getServiceCode());
                pstmt.setString(2, service.getServiceName());
                pstmt.setBoolean(3, service.isActive());
                pstmt.setBoolean(4, service.isSuspended());
                int affected = pstmt.executeUpdate();
                if (affected > 0) {
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) service.setServiceId(rs.getInt(1));
                    }
                    return true;
                }
                return false;
            }
        } catch (SQLException ex) {
            int nextId = fallbackServices.stream().mapToInt(ServiceType::getServiceId).max().orElse(0) + 1;
            service.setServiceId(nextId);
            service.setSuspended(false);
            fallbackServices.add(service);
            return true;
        }
    }

    public ServiceType getServiceById(int id) throws SQLException {
        String sql = "SELECT * FROM service_types WHERE service_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public ServiceType getServiceByCode(String code) throws SQLException {
        String sql = "SELECT * FROM service_types WHERE service_code = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, code);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<ServiceType> getAllServices() throws SQLException {
        if (connection == null) {
            return getFallbackServices();
        }
        try {
            List<ServiceType> list = new ArrayList<>();
            String sql = "SELECT * FROM service_types ORDER BY service_id";
            try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            return getFallbackServices();
        }
    }

    public List<ServiceType> getActiveServices() throws SQLException {
        if (connection == null) {
            return getFallbackServices();
        }
        List<ServiceType> list = new ArrayList<>();
        String sql = "SELECT * FROM service_types WHERE is_active = TRUE ORDER BY service_id";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean updateService(ServiceType service) throws SQLException {
        if (connection == null) {
            for (ServiceType existing : fallbackServices) {
                if (existing.getServiceId() == service.getServiceId()) {
                    existing.setServiceCode(service.getServiceCode());
                    existing.setServiceName(service.getServiceName());
                    existing.setActive(service.isActive());
                    existing.setSuspended(service.isSuspended());
                    return true;
                }
            }
            return false;
        }

        String sql = "UPDATE service_types SET service_code = ?, service_name = ?, is_active = ?, is_suspended = ? WHERE service_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, service.getServiceCode());
            pstmt.setString(2, service.getServiceName());
            pstmt.setBoolean(3, service.isActive());
            pstmt.setBoolean(4, service.isSuspended());
            pstmt.setInt(5, service.getServiceId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteService(int id) throws SQLException {
        if (connection == null) {
            return fallbackServices.removeIf(service -> service.getServiceId() == id);
        }

        String sql = "DELETE FROM service_types WHERE service_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    private void initializeFallbackServices() {
        if (fallbackInitialized) {
            return;
        }
        fallbackServices.clear();
        ServiceType service1 = new ServiceType();
        service1.setServiceId(1);
        service1.setServiceCode("NA");
        service1.setServiceName("New Account");
        service1.setActive(true);
        service1.setSuspended(false);
        fallbackServices.add(service1);

        ServiceType service2 = new ServiceType();
        service2.setServiceId(2);
        service2.setServiceCode("CD");
        service2.setServiceName("Cash Deposit");
        service2.setActive(true);
        service2.setSuspended(false);
        fallbackServices.add(service2);

        ServiceType service3 = new ServiceType();
        service3.setServiceId(3);
        service3.setServiceCode("CW");
        service3.setServiceName("Cash Withdrawal");
        service3.setActive(true);
        service3.setSuspended(false);
        fallbackServices.add(service3);

        ServiceType service4 = new ServiceType();
        service4.setServiceId(4);
        service4.setServiceCode("CO");
        service4.setServiceName("Complaint");
        service4.setActive(true);
        service4.setSuspended(false);
        fallbackServices.add(service4);

        ServiceType service5 = new ServiceType();
        service5.setServiceId(5);
        service5.setServiceCode("GI");
        service5.setServiceName("General Inquiry");
        service5.setActive(true);
        service5.setSuspended(false);
        fallbackServices.add(service5);
        fallbackInitialized = true;
    }

    private List<ServiceType> getFallbackServices() {
        return new ArrayList<>(fallbackServices);
    }

    private ServiceType mapRow(ResultSet rs) throws SQLException {
        ServiceType st = new ServiceType();
        st.setServiceId(rs.getInt("service_id"));
        st.setServiceCode(rs.getString("service_code"));
        st.setServiceName(rs.getString("service_name"));
        st.setActive(rs.getBoolean("is_active"));
        st.setSuspended(rs.getBoolean("is_suspended"));
        st.setCreatedAt(rs.getTimestamp("created_at"));
        return st;
    }
}