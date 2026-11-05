package core.domain

import core.domain.exceptions.InvalidVersionException

@ConsistentCopyVisibility
data class Version private constructor (
    private val version: String,
) {
    override fun toString(): String = version

    companion object {
        fun parse(version: String?): Version {
            if (version.isNullOrEmpty() || !validate(version))
                throw InvalidVersionException("A versão $version é inválida, deve conter apenas numeros e letras")

            return Version(version)
        }

        private val validationRegex = "^[A-Za-z0-9][A-Za-z0-9._+-]{0,49}$".toRegex()

        fun validate(input: String): Boolean {
            if (input.isEmpty()) return false
            return validationRegex.matches(input)
        }
    }
}