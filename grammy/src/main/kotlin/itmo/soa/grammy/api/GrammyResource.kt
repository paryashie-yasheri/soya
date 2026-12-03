package itmo.soa.grammy.api

import itmo.soa.grammy.model.MusicGenre
import itmo.soa.grammy.model.NominationResponse
import itmo.soa.grammy.model.SingleAddedResponse
import itmo.soa.grammy.service.ApiException
import itmo.soa.grammy.service.GrammyService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(path = ["/grammy/bands"], produces = [MediaType.APPLICATION_JSON_VALUE])
class GrammyResource(private val service: GrammyService) {
    @PostMapping("/{band-id}/singles/add")
    fun addSingle(
        @PathVariable("band-id") bandIdValue: String,
        @RequestParam(name = "single-name", required = false) singleName: String?,
    ): ResponseEntity<SingleAddedResponse> {
        val bandId = parseBandId(bandIdValue)
        if (singleName.isNullOrBlank()) invalid("Query parameter single-name must not be blank")
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addSingle(bandId, singleName.trim()))
    }

    @PostMapping("/{band-id}/nominate/{genre}")
    fun nominate(
        @PathVariable("band-id") bandIdValue: String,
        @PathVariable("genre") genreValue: String,
    ): ResponseEntity<NominationResponse> {
        val bandId = parseBandId(bandIdValue)
        val genre = try { MusicGenre.valueOf(genreValue) } catch (_: IllegalArgumentException) {
            invalid("Path parameter genre is invalid")
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.nominate(bandId, genre))
    }

    private fun parseBandId(value: String): Long = value.toLongOrNull()?.takeIf { it > 0 }
        ?: invalid("Path parameter band-id must be an integer greater than 0")

    private fun invalid(message: String): Nothing = throw ApiException(400, "INVALID_REQUEST_PARAMETER", message)
}
