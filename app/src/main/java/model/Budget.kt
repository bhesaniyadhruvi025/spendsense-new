package model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budget")
data class Budget(
    @PrimaryKey val month: String, // Month name (e.g., "April") as primary key to allow easy updates
    val limitAmount: Double
)
