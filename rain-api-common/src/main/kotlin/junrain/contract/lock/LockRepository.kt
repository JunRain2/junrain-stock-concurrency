package junrain.contract.lock

interface LockRepository {
    fun <T> executeWithLock(vararg keys: String, action: () -> T): T
}