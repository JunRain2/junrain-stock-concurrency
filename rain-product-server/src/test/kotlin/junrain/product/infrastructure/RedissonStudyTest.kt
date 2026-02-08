package junrain.product.infrastructure

import eu.rekawek.toxiproxy.model.ToxicDirection
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import junrain.config.RedisTestContainersConfig.Companion.redisProxy
import org.redisson.api.BatchOptions
import org.redisson.api.RedissonClient
import org.redisson.client.RedisConnectionException
import org.redisson.client.RedisException
import org.redisson.client.RedisResponseTimeoutException
import org.springframework.boot.test.context.SpringBootTest
import java.util.concurrent.TimeUnit

@SpringBootTest
class RedissonStudyTest(
    private val redissonClient: RedissonClient
) : DescribeSpec({

    isolationMode = IsolationMode.InstancePerLeaf

    afterEach {
        redissonClient.keys.flushdb()
        redisProxy.toxics().all.forEach { it.remove() }
    }

    describe("Redis 파이프라인(Batch)에서") {
        val batch = redissonClient.createBatch(
            BatchOptions.defaults()
                .executionMode(BatchOptions.ExecutionMode.IN_MEMORY)
                .responseTimeout(3, TimeUnit.SECONDS)
        )

        context("실행 중 예외가 발생했을 때") {
            val key1 = "key:1"
            val key2 = "key:2"
            val value = 1L

            redissonClient.getBucket<String>(key1).set("dump")

            batch.getAtomicLong(key1).addAndGetAsync(value)
            batch.getAtomicLong(key2).addAndGetAsync(value)

            it("실패한 연산을 제외한 연산은 성공한다.") {
                shouldThrowExactly<RedisException> { batch.execute() }

                redissonClient.getAtomicLong(key2).get() shouldBe value
            }
        }

        context("다수의 작업에 예외가 발생했을 때") {
            val keys = List(6) { "key:$it" }
            keys.forEach {
                redissonClient.getBucket<String>(it).set("invalid")
            }

            keys.forEach {
                batch.getAtomicLong(it).addAndGetAsync(1L)
            }

            it("첫 번째 key만 에러 메시지에 포함한다") {
                val exception = shouldThrowExactly<RedisException> {
                    batch.execute()
                }

                exception.message shouldContain keys[0]
                exception.message shouldNotContain keys[1]
            }
        }

        context("DOWNSTREAM Timeout이 발생했을 때") {
            val key = "key:1"
            batch.getAtomicLong(key).addAndGetAsync(1L)

            it("재시도를 포함한 5회의 연산이 적용된다.") {
                val toxi = redisProxy.toxics().timeout("timeout", ToxicDirection.DOWNSTREAM, 0)
                shouldThrowExactly<RedisResponseTimeoutException> { batch.execute() }
                toxi.remove()

                val result = redissonClient.getAtomicLong(key).get()
                // 1회 + 재시도 기본값 4회 = 5회
                result shouldBe 5
            }
        }

        context("RedisConnectionException이 발생했을 때") {
            val key = "key:1"
            batch.getAtomicLong(key).addAndGetAsync(1L)

            redisProxy.disable()
            shouldThrow<RedisConnectionException> { batch.execute() }
            redisProxy.enable()

            it("연산이 적용되지 않는다.") {
                val result = redissonClient.getAtomicLong(key).get()
                result shouldBe 0
            }
        }
    }

    describe("Redis Timeout에서") {
        context("UPSTREAM Timeout이 발생했을 때") {
            val key = "key:1"

            it("연산이 적용되지 않는다.") {
                val toxi = redisProxy.toxics().timeout("cut", ToxicDirection.UPSTREAM, 0)
                shouldThrowExactly<RedisResponseTimeoutException> {
                    redissonClient.getAtomicLong(key).set(10L)
                }
                toxi.remove()

                val result = redissonClient.getAtomicLong(key).get()
                result shouldBe 0
            }
        }
    }

    describe("Redis Bucket에서") {
        context("이미 존재하는 key에 setIfAbsent(NX 옵션)로 저장하면") {
            val key = "key:1"
            val value = 10L
            val value2 = 20L

            redissonClient.getBucket<Long>(key).set(value)
            val result = redissonClient.getBucket<Long>(key).setIfAbsent(value2)

            it("저장에 실패한다.") {
                result.shouldBeFalse()

                val redisValue = redissonClient.getBucket<Long>(key).get()
                redisValue shouldNotBe value2
                redisValue shouldBe value
            }
        }

        context("Bucket으로 저장된 Long 값에 AtomicLong 연산을 적용하면") {
            val key = "key:1"
            redissonClient.getBucket<Long>(key).set(10)

            it("실패한다.") {
                shouldThrow<RedisException> {
                    redissonClient.getAtomicLong(key).get()
                }
            }
        }
    }
})
