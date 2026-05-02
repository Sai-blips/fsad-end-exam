package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.Date;

public class ClientDemo {

    public static void main(String[] args) {
        // Create SessionFactory
        SessionFactory sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
        
        insertRecord(sessionFactory);
        updateRecord(sessionFactory);
        
        sessionFactory.close();
    }

    private static void insertRecord(SessionFactory sessionFactory) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // I. Insert records using a persistent object.
            Ticket ticket1 = new Ticket(1, "Concert Ticket", new Date(), "Booked", 150.0);
            Ticket ticket2 = new Ticket(2, "Movie Ticket", new Date(), "Available", 15.0);

            session.save(ticket1);
            session.save(ticket2);

            transaction.commit();
            System.out.println("Records inserted successfully!");

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    private static void updateRecord(SessionFactory sessionFactory) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // II. Update fields such as Name and Status based on the ID using HQL with positional parameters.
            String hql = "UPDATE Ticket t SET t.name = ?1, t.status = ?2 WHERE t.id = ?3";
            Query<?> query = session.createQuery(hql);
            
            // Set positional parameters (1-based index)
            query.setParameter(1, "VIP Concert Ticket");
            query.setParameter(2, "Confirmed");
            query.setParameter(3, 1); // Updating Ticket with ID 1

            int result = query.executeUpdate();
            transaction.commit();

            System.out.println("Number of records updated: " + result);
            
            // Display what was updated
            if (result > 0) {
                // Fetch the updated record from the database to show its new state
                Ticket updatedTicket = session.get(Ticket.class, 1);
                System.out.println("Updated Record Details: " + updatedTicket.toString());
            }

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
