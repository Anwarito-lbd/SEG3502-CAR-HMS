package seg3102.carhms.infrastructure.security

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.PasswordHasher
import seg3102.carhms.domain.identity.valueobjects.PasswordHash

@Component
class BCryptPasswordHasher(private val passwordEncoder: PasswordEncoder) : PasswordHasher {
    override fun hash(rawPassword: String): PasswordHash = PasswordHash(passwordEncoder.encode(rawPassword))

    override fun matches(rawPassword: String, hash: PasswordHash): Boolean =
        passwordEncoder.matches(rawPassword, hash.value)
}
