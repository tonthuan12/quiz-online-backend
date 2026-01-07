package com.quizserver.service.contact;

import com.quizserver.entities.Contact;

import java.util.List;

public interface ContactService {

    Contact createContact(Contact contact);
    List<Contact> getAllContacts();
    Contact replyToContact(Long id, String reply);
}
