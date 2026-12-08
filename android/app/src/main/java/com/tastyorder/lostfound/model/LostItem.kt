package com.tastyorder.lostfound.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ItemStatus(val label: String) {
    STORED("보관중"),
    RETURNED("반환완료"),
    TRANSFER("이관대상")
}

data class LostItem(
    val id: String,
    val itemName: String,
    val category: String,
    val location: String,
    val dateFound: LocalDate,
    val retentionDays: Int = 30,
    val isReturned: Boolean = false
) {
    fun elapsedDays(referenceDate: LocalDate = LocalDate.now()): Long {
        return ChronoUnit.DAYS.between(dateFound, referenceDate)
    }

    fun computedStatus(referenceDate: LocalDate = LocalDate.now()): ItemStatus {
        if (isReturned) return ItemStatus.RETURNED
        return if (elapsedDays(referenceDate) >= retentionDays) {
            ItemStatus.TRANSFER
        } else {
            ItemStatus.STORED
        }
    }

    fun remainingDays(referenceDate: LocalDate = LocalDate.now()): Long {
        return (retentionDays - elapsedDays(referenceDate)).coerceAtLeast(0)
    }
}

object MockLostItemsRepository {
    val categories = listOf(
        "전자기기",
        "지갑/카드",
        "의류/잡화",
        "서적/문구",
        "귀금속",
        "기타"
    )

    fun initialItems(): List<LostItem> {
        val today = LocalDate.now()
        return listOf(
            LostItem(
                id = "1",
                itemName = "무선 이어폰 케이스 (화이트)",
                category = "전자기기",
                location = "학생회관 1층 카페 앞",
                dateFound = today.minusDays(4),
                retentionDays = 30,
                isReturned = false
            ),
            LostItem(
                id = "2",
                itemName = "네이비 접이식 우산",
                category = "의류/잡화",
                location = "중앙도서관 2층 열람실 입구",
                dateFound = today.minusDays(12),
                retentionDays = 30,
                isReturned = false
            ),
            LostItem(
                id = "3",
                itemName = "검정색 카드지갑",
                category = "지갑/카드",
                location = "공학관 3층 자판기 옆",
                dateFound = today.minusDays(33),
                retentionDays = 30,
                isReturned = false
            ),
            LostItem(
                id = "4",
                itemName = "스테인리스 텀블러",
                category = "기타",
                location = "인문관 102호 강의실",
                dateFound = today.minusDays(7),
                retentionDays = 14,
                isReturned = true
            )
        )
    }
}
