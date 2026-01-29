package ktx.wait.domain

import java.util.UUID

object TestKeys {
  const val TEST_USERS_SET = "ktx:test:users"

  fun runUsersKey(runId: UUID): String = "ktx:test:run:$runId:users"

  fun forceWaitUntilKey(userId: String): String = "ktx:test:forceWaitUntil:$userId"
}
