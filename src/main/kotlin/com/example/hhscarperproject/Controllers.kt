package com.example.hhscarperproject

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/vacancies")
class VacancyController(
    private val vacancyService: VacancyService,
    private val vacancyRepository: VacancyRepository
) {

    // POST /api/vacancies/fetch?keyword=java&pages=2
    @PostMapping("/fetch")
    fun fetch(
        @RequestParam keyword: String,
        @RequestParam(required = false, defaultValue = "1") pages: Int
    ): FetchResponse {
        val saved = vacancyService.fetchAndStore(keyword, pagesToLoad = pages)
        return FetchResponse(
            message = "Fetched and stored $saved vacancies for keyword '$keyword'"
        )
    }

    data class FetchResponse(val message: String)

    // GET /api/vacancies?keyword=java&city=Tashkent&minSalary=1000&schedule=remote
    @GetMapping
    fun searchByFilter(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(required = false) city: String?,
        @RequestParam(required = false) minSalary: Long?,
        @RequestParam(required = false) maxSalary: Long?,
        @RequestParam(required = false) schedule: String? // scheduleId from HH
    ): List<VacancyDto> {

        val results = vacancyService.findByFilters(
            keyword = keyword,
            city = city,
            minSalary = minSalary,
            maxSalary = maxSalary,
            scheduleId = schedule
        )

        return results.map { VacancyDto.fromEntity(it) }
    }

    // GET /api/vacancies/{id}
    @GetMapping("/{id}")
    fun getOne(@PathVariable id: String): VacancyDto =
        vacancyRepository.findById(id)
            .map { VacancyDto.fromEntity(it) }
            .orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "Vacancy $id not found")
            }

    data class VacancyDto(
        val id: String,
        val title: String,
        val createdAt: String?,
        val premium: Boolean?,
        val employerName: String?,
        val areaName: String?,
        val salaryFrom: Long?,
        val salaryTo: Long?,
        val salaryCurrency: String?,
        val addressCity: String?,
        val webUrl: String?
    ) {
        companion object {
            fun fromEntity(v: VacancyEntity) = VacancyDto(
                id = v.id,
                title = v.title,
                createdAt = v.createdAt?.toString(),
                premium = v.premium,
                employerName = v.employerName,
                areaName = v.areaName,
                salaryFrom = v.salaryFrom,
                salaryTo = v.salaryTo,
                salaryCurrency = v.salaryCurrency,
                addressCity = v.addressCity,
                webUrl = v.webUrl
            )
        }
    }
}

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val telegramAuthService: TelegramAuthService,
    private val userService: UserService
) {

    // GET /api/auth/telegram?...
    @GetMapping("/telegram")
    fun telegramCallback(
        @RequestParam allParams: Map<String, String>,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): String {

        if (!telegramAuthService.verifyTelegramData(allParams)) {
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            return "Invalid Telegram login data"
        }

        val telegramId = allParams["id"] ?: return "Missing id"
        val username = allParams["username"]
        val firstName = allParams["first_name"]
        val lastName = allParams["last_name"]

        val user = userService.findOrCreateFromTelegram(
            telegramId = telegramId,
            username = username,
            firstName = firstName,
            lastName = lastName
        )

        val auth = UsernamePasswordAuthenticationToken(
            user.id,
            null,
            listOf(SimpleGrantedAuthority("ROLE_USER"))
        )

        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = auth
        SecurityContextHolder.setContext(context)

        request.session.setAttribute("SPRING_SECURITY_CONTEXT", context)

        return "Logged in as ${username ?: firstName ?: telegramId}"
    }

    @GetMapping("/me")
    fun me(): Any {
        val auth = SecurityContextHolder.getContext().authentication
        return mapOf(
            "principal" to auth?.principal,
            "authorities" to auth?.authorities?.map { it.authority }
        )
    }
}
