package com.quizserver.service.contact;

import com.quizserver.entities.Contact;
import com.quizserver.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContactServiceImpl implements ContactService{

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public Contact createContact(Contact contact) {
        return contactRepository.save(contact);
    }

    @Override
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    @Override
    public Contact replyToContact(Long id, String reply) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy liên hệ"));

        // Gửi email phản hồi
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(contact.getEmail());
        message.setSubject("Phản hồi từ hệ thống hỗ trợ");
        message.setText("Xin chào " + contact.getName() + ",\n\n" + reply + "\n\nTrân trọng,\nĐội ngũ hỗ trợ");
        mailSender.send(message);

        // Cập nhật DB
        contact.setReply(reply);
        contact.setReplyAt(LocalDateTime.now());
        return contactRepository.save(contact);
    }
}
