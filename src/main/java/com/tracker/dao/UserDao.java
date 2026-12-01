package com.tracker.dao;

import com.tracker.model.User;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserDao {

    @Autowired
    private SessionFactory sessionFactory;

    public void save(User user) {
        sessionFactory.getCurrentSession().save(user);
    }

    @SuppressWarnings("unchecked")
    public User findByUsername(String username) {
        List<User> list = sessionFactory.getCurrentSession()
                .createQuery("FROM User WHERE username = :uname")
                .setParameter("uname", username)
                .list();
        return list.isEmpty() ? null : list.get(0);
    }

    public long countUsers() {
        return (Long) sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(u) FROM User u")
                .uniqueResult();
    }
}