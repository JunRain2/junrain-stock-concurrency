package junrain.member.command.domain

import junrain.config.r2dbc.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("members")
data class Member(
    @Id
    override val id: Long? = null,
    val memberType: MemberType,
    val name: String,
    @CreatedDate
    @Column("created_at")
    override var createdAt: LocalDateTime? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: LocalDateTime? = null,
    @Column("deleted_at")
    override var deletedAt: LocalDateTime? = null
) : BaseEntity {
    fun isSeller(): Boolean {
        return memberType == MemberType.SELLER
    }
}