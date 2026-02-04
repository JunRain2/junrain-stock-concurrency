package junrain.member.command.domain

import jakarta.persistence.*
import junrain.config.jpa.BaseEntity

@Entity
@Table(name = "members")
class Member(
    @Column(name = "member_type")
    @Enumerated(EnumType.STRING)
    val memberType: MemberType,
    @Column(name = "member_name")
    val name: String
) : BaseEntity() {
    fun isSeller(): Boolean {
        return memberType == MemberType.SELLER
    }
}