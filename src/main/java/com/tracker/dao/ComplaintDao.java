package com.tracker.dao;

import com.tracker.model.Complaint;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ComplaintDao {

    @Autowired
    private SessionFactory sessionFactory;

    public void save(Complaint complaint) {
        sessionFactory.getCurrentSession().save(complaint);
    }

    public void update(Complaint complaint) {
        sessionFactory.getCurrentSession().update(complaint);
    }

    @SuppressWarnings("unchecked")
    public List<Complaint> getAllComplaints() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Complaint ORDER BY id DESC")
                .list();
    }

    @SuppressWarnings("unchecked")
    public List<Complaint> getComplaintsByUser(String username) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Complaint WHERE lodgedBy = :uname ORDER BY id DESC")
                .setParameter("uname", username)
                .list();
    }

    public Complaint getById(int id) {
        return sessionFactory.getCurrentSession().get(Complaint.class, id);
    }

    public void delete(int id) {
        Complaint c = getById(id);
        if (c != null) {
            sessionFactory.getCurrentSession().delete(c);
        }
    }
}