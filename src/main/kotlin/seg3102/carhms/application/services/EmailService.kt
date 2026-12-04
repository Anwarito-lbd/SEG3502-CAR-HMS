package seg3102.carhms.application.services

/** Service de courriel transactionnel (SMTP), extérieur au domaine. */
interface EmailService {
    fun send(to: String, subject: String, body: String)
}
