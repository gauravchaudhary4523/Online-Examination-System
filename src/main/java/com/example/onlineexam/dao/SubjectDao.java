package com.example.onlineexam.dao;

import com.example.onlineexam.db.Database;
import com.example.onlineexam.model.Subject;
import java.sql.*;
import java.util.*;

public class SubjectDao {
    public List<Subject> listAll() {
        List<Subject> out = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT id,name FROM subject");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Subject s = new Subject();
                s.setId(rs.getLong("id"));
                s.setName(rs.getString("name"));
                out.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }
}
