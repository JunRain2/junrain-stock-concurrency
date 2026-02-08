package junrain.member.command.domain

import junrain.config.r2dbc.BaseEntity
import org.springframework.data.relational.core.mapping.Table

@Table("members")
class Member(
    val memberType: MemberType,
    val name: String,
) : BaseEntity() {
    fun isSeller(): Boolean {
        return memberType == MemberType.SELLER
    }
}