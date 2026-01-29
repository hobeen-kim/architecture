package ktx.reservation.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.StringRedisSerializer

@Configuration
class RedisConfig {
  @Bean
  fun redisObjectMapper(): ObjectMapper {
    return jacksonObjectMapper()
      .findAndRegisterModules()
      .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
  }

  @Bean
  fun redisTemplate(connectionFactory: RedisConnectionFactory, redisObjectMapper: ObjectMapper): RedisTemplate<String, Any> {
    val template = RedisTemplate<String, Any>()
    template.connectionFactory = connectionFactory
    val json = GenericJackson2JsonRedisSerializer(redisObjectMapper)
    template.keySerializer = StringRedisSerializer()
    template.valueSerializer = json
    template.hashKeySerializer = StringRedisSerializer()
    template.hashValueSerializer = json
    template.afterPropertiesSet()
    return template
  }
}
