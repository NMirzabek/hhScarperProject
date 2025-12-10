package com.example.hhscarperproject

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import org.springframework.beans.factory.annotation.Value
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Service
class VacancyService(
    private val hhClient: HhClient,
    private val vacancyRepository: VacancyRepository
) {

    private val hhDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ")

    @Transactional
    fun fetchAndStore(keyword: String, pagesToLoad: Int = 1, perPage: Int = 20): Int {
        var savedCount = 0

        for (page in 0 until pagesToLoad) {
            val response = hhClient.searchVacancies(keyword, page, perPage)
            val entities = response.items.map { toEntity(it) }

            entities.forEach { entity ->
                vacancyRepository.save(entity)
                savedCount++
            }

            if (page >= response.pages - 1) break
        }

        return savedCount
    }

    fun searchLocal(keyword: String): List<VacancyEntity> =
        vacancyRepository.searchByTitle(keyword)

    fun findBySalaryRange(minSalary: Long?, maxSalary: Long?): List<VacancyEntity> =
        vacancyRepository.findBySalaryRange(minSalary, maxSalary)

    fun findByFilters(
        keyword: String?,
        city: String?,
        minSalary: Long?,
        maxSalary: Long?,
        scheduleId: String?
    ): List<VacancyEntity> =
        vacancyRepository.findByFilters(keyword, city, minSalary, maxSalary, scheduleId)

    private fun toEntity(v: HhVacancySimple): VacancyEntity {
        val createdAt = v.createdAt?.let {
            OffsetDateTime.parse(it, hhDateFormatter)
        }

        return VacancyEntity(
            id = v.id,
            title = v.name,
            createdAt = createdAt,
            premium = v.premium,
            responseRequired = v.responseLetterRequired,
            typeId = v.type?.id,
            typeName = v.type?.name,
            salaryFrom = v.salary?.from,
            salaryTo = v.salary?.to,
            salaryCurrency = v.salary?.currency,
            areaId = v.area?.id,
            areaName = v.area?.name,
            employerId = v.employer?.id,
            employerName = v.employer?.name,
            addressRaw = v.address?.raw,
            addressCity = v.address?.city,
            addressLat = v.address?.lat,
            addressLng = v.address?.lng,
            apiUrl = v.url,
            webUrl = v.alternateUrl,
            scheduleId = v.schedule?.id,
            scheduleName = v.schedule?.name
        )
    }
}

@Service
class UserService(
    private val userRepository: UserRepository
) {

    fun findOrCreateFromTelegram(
        telegramId: String,
        username: String?,
        firstName: String?,
        lastName: String?
    ): User {
        val existing = userRepository.findByTelegramId(telegramId)
        if (existing != null) return existing

        val newUser = User(
            telegramId = telegramId,
            username = username,
            firstName = firstName,
            lastName = lastName
        )
        return userRepository.save(newUser)
    }
}

@Service
class TelegramAuthService(
    @Value("\${telegram.bot-token}")
    private val botToken: String
) {

    fun verifyTelegramData(data: Map<String, String>): Boolean {
        val hash = data["hash"] ?: return false

        val dataCheckString = data.entries
            .filter { it.key != "hash" }
            .sortedBy { it.key }
            .joinToString("\n") { "${it.key}=${it.value}" }

        val secretKey = MessageDigest.getInstance("SHA-256")
            .digest(botToken.toByteArray(Charsets.UTF_8))

        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secretKey, "HmacSHA256"))
        val calcHash = mac.doFinal(dataCheckString.toByteArray(Charsets.UTF_8))

        val calcHex = calcHash.joinToString("") { "%02x".format(it) }

        return calcHex.equals(hash, ignoreCase = true)
    }
}