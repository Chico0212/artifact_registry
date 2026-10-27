package core.domain

data class Version(
    val version: String,
) {
    fun validate() = "^[A-Za-z0-9][A-Za-z0-9._+-]{0,49}\$"
}