package com.langly.langly_android.review.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "review_groups",
    indices = [Index(value = ["nameKey"], unique = true)]
)
data class ReviewGroup(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val nameKey: String,
    val createdAt: Long
)