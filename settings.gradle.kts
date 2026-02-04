rootProject.name = "stock-concurrency"

include(":rain-api-common")

// Member 도메인
include(":rain-member-server:rain-member-api")
include(":rain-member-server")

// Product 도메인
include(":rain-product-server:rain-product-api")
include(":rain-product-server")

// Order 도메인
include(":rain-order-server")