package infra.controllers

import core.domain.exceptions.InvalidArtifactException
import core.domain.exceptions.InvalidChannelException
import core.domain.exceptions.InvalidVersionException
import core.external.exceptions.ArtifactContentNotFound
import core.external.exceptions.ArtifactNotFoundException
import core.external.exceptions.DuplicateArtifactException
import core.external.exceptions.DuplicateStableVersionExecption
import core.external.exceptions.NullContentException
import core.external.exceptions.StableVersionNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

data class Result(val status: HttpStatus, val message: String)

@ControllerAdvice
class ControllerAdvice: ResponseEntityExceptionHandler() {
    @ExceptionHandler(
        InvalidVersionException::class,
        InvalidArtifactException::class,
        InvalidChannelException::class,
        DuplicateArtifactException::class,
        DuplicateStableVersionExecption::class,
        NullContentException::class)
    fun badRequestExceptionHandler(e: Exception): ResponseEntity<Result>
        = ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(
                Result(
                    HttpStatus.BAD_REQUEST,
                    e.message ?: "Artefato inválido, verificar versão, canal ou corpo"
                )
            )

    @ExceptionHandler(
        ArtifactNotFoundException::class,
        ArtifactContentNotFound::class,
        StableVersionNotFoundException::class)
    fun notFoundExceptionHandler(e: Exception): ResponseEntity<Result>
        = ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(
                Result(
                    HttpStatus.NOT_FOUND,
                    e.message ?: "Artefato não encontrado"
                )
            )
}
