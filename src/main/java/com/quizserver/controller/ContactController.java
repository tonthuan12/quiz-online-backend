package com.quizserver.controller;

import com.quizserver.entities.Contact;
import com.quizserver.service.contact.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin("*")
public class ContactController {

    @Autowired
    private ContactService contactService;

    // API tạo mới Contact
    @PostMapping("/create")
    public ResponseEntity<Contact> createContact(@RequestBody Contact contact) {
        Contact savedContact = contactService.createContact(contact);
        return ResponseEntity.ok(savedContact);
    }

    @GetMapping("/all")
    public List<Contact> getAllContacts() {
        return contactService.getAllContacts();

    }

    @PostMapping("/reply/{id}")
    public ResponseEntity<Contact> replyToContact(
            @PathVariable Long id,
            @RequestParam String reply
    ) {
        Contact updated = contactService.replyToContact(id, reply);
        return ResponseEntity.ok(updated);
    }




}
