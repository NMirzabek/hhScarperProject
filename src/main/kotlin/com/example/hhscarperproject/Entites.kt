package com.example.hhscarperproject

import jakarta.persistence.*
import java.time.OffsetDateTime

@MappedSuperclass
abstract class BaseEntity {

    @Column(name = "sys_created_at", updatable = false)
    var sysCreatedAt: OffsetDateTime? = null

    @Column(name = "sys_updated_at")
    var sysUpdatedAt: OffsetDateTime? = null

    @PrePersist
    fun onCreate() {
        val now = OffsetDateTime.now()
        sysCreatedAt = now
        sysUpdatedAt = now
    }

    @PreUpdate
    fun onUpdate() {
        sysUpdatedAt = OffsetDateTime.now()
    }
}

@Entity
@Table(name = "vacancies")
data class VacancyEntity(
    @Id
    @Column(name = "id", nullable = false)
    val id: String,

    @Column(name = "title", nullable = false)
    val title: String,

    // from HH API
    @Column(name = "created_at")
    val createdAt: OffsetDateTime? = null,

    @Column(name = "premium")
    val premium: Boolean? = null,

    @Column(name = "response_required")
    val responseRequired: Boolean? = null,

    @Column(name = "type_id")
    val typeId: String? = null,

    @Column(name = "type_name")
    val typeName: String? = null,

    @Column(name = "salary_from")
    val salaryFrom: Long? = null,

    @Column(name = "salary_to")
    val salaryTo: Long? = null,

    @Column(name = "salary_currency")
    val salaryCurrency: String? = null,

    @Column(name = "area_id")
    val areaId: String? = null,

    @Column(name = "area_name")
    val areaName: String? = null,

    @Column(name = "employer_id")
    val employerId: String? = null,

    @Column(name = "employer_name")
    val employerName: String? = null,

    @Column(name = "address_raw", columnDefinition = "TEXT")
    val addressRaw: String? = null,

    @Column(name = "address_city")
    val addressCity: String? = null,

    @Column(name = "address_lat")
    val addressLat: Double? = null,

    @Column(name = "address_lng")
    val addressLng: Double? = null,

    @Column(name = "api_url")
    val apiUrl: String? = null,

    @Column(name = "web_url")
    val webUrl: String? = null,

    @Column(name = "schedule_id")
    val scheduleId: String? = null,

    @Column(name = "schedule_name")
    val scheduleName: String? = null,
) : BaseEntity()

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "telegram_id", unique = true, nullable = false)
    val telegramId: String,

    @Column(name = "username")
    val username: String? = null,

    @Column(name = "first_name")
    val firstName: String? = null,

    @Column(name = "last_name")
    val lastName: String? = null
) : BaseEntity()