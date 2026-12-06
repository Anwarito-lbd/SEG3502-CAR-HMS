package seg3102.carhms.infrastructure.external

import org.slf4j.LoggerFactory
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.EmailService

@Component
class SmtpEmailService(private val mailSender: JavaMailSender) : EmailService {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun send(to: String, subject: String, body: String) {
        val message = SimpleMailMessage()
        message.setFrom(FROM)
        message.setTo(to)
        message.setSubject(subject)
        message.setText(body)
        mailSender.send(message)
        log.info("Courriel envoyé à {} — {}", to, subject)
    }

    companion object {
        const val FROM = "cairn@carhms.local"
    }
}
