package com.example.hhscarperproject

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface VacancyRepository : JpaRepository<VacancyEntity, String> {

    @Query("select v from VacancyEntity v where lower(v.title) like lower(concat('%', :keyword, '%'))")
    fun searchByTitle(@Param("keyword") keyword: String): List<VacancyEntity>

    @Query(
        """
        select v from VacancyEntity v
        where (:minSalary is null or (v.salaryTo is null or v.salaryTo >= :minSalary))
          and (:maxSalary is null or (v.salaryFrom is null or v.salaryFrom <= :maxSalary))
        """
    )
    fun findBySalaryRange(
        @Param("minSalary") minSalary: Long?,
        @Param("maxSalary") maxSalary: Long?
    ): List<VacancyEntity>

    @Query(
        """
        SELECT *
        FROM vacancies v
        WHERE (:keyword   IS NULL OR v.title        ILIKE CONCAT('%', :keyword, '%'))
          AND (:city      IS NULL OR v.address_city ILIKE CONCAT('%', :city, '%'))
          AND (:minSalary IS NULL OR v.salary_to    >= :minSalary)
          AND (:maxSalary IS NULL OR v.salary_from  <= :maxSalary)
          AND (:scheduleId IS NULL OR v.schedule_id = :scheduleId)
        """,
        nativeQuery = true
    )
    fun findByFilters(
        @Param("keyword") keyword: String?,
        @Param("city") city: String?,
        @Param("minSalary") minSalary: Long?,
        @Param("maxSalary") maxSalary: Long?,
        @Param("scheduleId") scheduleId: String?
    ): List<VacancyEntity>
}

interface UserRepository : JpaRepository<User, Long> {

    fun findByTelegramId(telegramId: String): User?
}
