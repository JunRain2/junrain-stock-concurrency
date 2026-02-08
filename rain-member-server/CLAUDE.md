# rain-member-server

회원 관리 서비스 (포트: 8082, DB: `rain_member_db`)

## 기술 특성
- **ORM**: Spring Data R2DBC (리액티브, JPA 아님)
- **비동기**: Kotlin Coroutines (`suspend` 함수)
- **BaseEntity**: `@Id var id: Long?`, `@CreatedDate`, `@LastModifiedDate`, `deletedAt` (소프트 삭제)

## API
- `GET /api/v1/members/me/seller?memberId={id}` - SELLER 여부 검증

## 도메인
- **Member**: `memberType` (BUYER/SELLER), `name`
- **MemberType**: enum (BUYER, SELLER)

## DB 스키마 (members)
- `id`, `member_type`, `name`, `created_at`, `updated_at`, `deleted_at`
- 인덱스: `idx_member_type`

## API 계약 (rain-member-api)
- `MemberApiContract`: Product 서버에서 SELLER 검증 시 사용
- `MemberRoleVerificationResponse`: `memberId`, `isSeller`

## 에러
- `MemberNotFoundException`: 회원 조회 실패 시
