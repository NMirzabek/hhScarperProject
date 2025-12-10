package com.example.hhscarperproject

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class HhSearchResponse(
    val found: Int,
    @JsonProperty("per_page")
    val perPage: Int,
    val page: Int,
    val pages: Int,
    val items: List<HhVacancySimple>
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class HhVacancySimple(
    val id: String,
    val name: String,
    val premium: Boolean? = null,
    @JsonProperty("created_at")
    val createdAt: String? = null,
    val url: String? = null,
    @JsonProperty("alternate_url")
    val alternateUrl: String? = null,
    val salary: HhSalary? = null,
    val area: HhArea? = null,
    val employer: HhEmployerShort? = null,
    val address: HhAddress? = null,
    @JsonProperty("response_letter_required")
    val responseLetterRequired: Boolean? = null,
    val type: HhEnumType? = null,
    val schedule: HhEnumType? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class HhSalary(
    val from: Long? = null,
    val to: Long? = null,
    val currency: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class HhArea(
    val id: String? = null,
    val name: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class HhEmployerShort(
    val id: String? = null,
    val name: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class HhAddress(
    val raw: String? = null,
    val city: String? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class HhEnumType(
    val id: String? = null,
    val name: String? = null
)
