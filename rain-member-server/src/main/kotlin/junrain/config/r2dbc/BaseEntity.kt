package junrain.config.r2dbc

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.relational.core.mapping.Column
import java.time.LocalDateTime

interface BaseEntity {
    @get:Id
    val id: Long?

    @get:CreatedDate
    @get:Column("created_at")
    var createdAt: LocalDateTime?

    @get:LastModifiedDate
    @get:Column("updated_at")
    var updatedAt: LocalDateTime?

    @get:Column("deleted_at")
    var deletedAt: LocalDateTime?

    fun delete() {
        deletedAt = LocalDateTime.now()
    }
}