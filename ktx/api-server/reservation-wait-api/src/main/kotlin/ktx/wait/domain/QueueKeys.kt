package ktx.wait.domain

object QueueKeys {
  const val QUEUE_ZSET = "ktx:queue"

  fun heartbeatKey(userId: String): String = "ktx:queue:hb:$userId"

  fun activeKey(userId: String): String = "ktx:active:$userId"
}
